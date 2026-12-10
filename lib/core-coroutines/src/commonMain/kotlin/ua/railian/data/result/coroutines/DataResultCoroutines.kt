package ua.railian.data.result.coroutines

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.all
import kotlinx.coroutines.flow.any
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.none
import kotlinx.coroutines.flow.onEach
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.DataResult.Failure
import ua.railian.data.result.DataResult.Success
import ua.railian.data.result.ExperimentalDataResultApi
import ua.railian.data.result.flatten
import ua.railian.data.result.fold
import ua.railian.data.result.getOrDefault
import ua.railian.data.result.getOrElse
import ua.railian.data.result.isFailure
import ua.railian.data.result.isSuccess
import ua.railian.data.result.onFailure
import ua.railian.data.result.onSuccess
import ua.railian.data.result.toDataResult

//region Factory
/**
 * Awaits this [Deferred] and wraps its value in a [Success],
 * mapping any thrown exception via [handleException].
 *
 * Bridges `async { ... }` computations into typed [DataResult] handling
 * without blocking the calling thread. [handleException] runs with [Factory]
 * in scope, so it can return either a [Failure] or recover into a [Success].
 *
 * - Rethrows [CancellationException][kotlinx.coroutines.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val deferred = async { api.fetchUser(id) }
 * val result: DataResult<User, ApiError> = deferred
 *     .awaitAsDataResult { failure(ApiError.Network(it)) }
 * ```
 */
public suspend fun <R, F, T : R> Deferred<T>.awaitAsDataResult(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
): DataResult<R, F> {
    return runCatching { await() }.toDataResult(handleException)
}
//endregion

//region Filters
/**
 * Emits only [Success] elements, dropping failures.
 *
 * Use [values] if you want the unwrapped values directly
 * instead of [Success] wrappers.
 *
 * ```kotlin
 * val successes: Flow<Success<User, Nothing>> = userFlow.filterIsSuccess()
 * ```
 *
 * @see values
 * @see filterIsFailure
 * @see skipSuccessIf
 */
public fun <T> Flow<DataResult<T, *>>.filterIsSuccess(
): Flow<Success<T, Nothing>> {
    return filterIsInstance<Success<T, Nothing>>()
}

/**
 * Emits only [Success] elements whose value matches [predicate],
 * dropping failures and non-matching successes.
 *
 * Unlike [skipSuccessIf], this also drops all [Failure] elements.
 *
 * ```kotlin
 * val activeUsers = userFlow.filterIsSuccess { it.isActive }
 * ```
 *
 * @see skipSuccessIf to drop specific successes while keeping failures.
 * @see filterIsFailure
 */
public inline fun <T> Flow<DataResult<T, *>>.filterIsSuccess(
    crossinline predicate: suspend (value: T) -> Boolean,
): Flow<Success<T, Nothing>> {
    return filterIsSuccess().filter { predicate(it.value) }
}

/**
 * Emits only [Failure] elements, dropping successes.
 *
 * Use [errors] if you want the unwrapped errors directly
 * instead of [Failure] wrappers.
 *
 * @see errors
 * @see filterIsSuccess
 * @see skipFailureIf
 */
public fun <E> Flow<DataResult<*, E>>.filterIsFailure(
): Flow<Failure<Nothing, E>> {
    return filterIsInstance<Failure<Nothing, E>>()
}

/**
 * Emits only [Failure] elements whose error matches [predicate],
 * dropping successes and non-matching failures.
 *
 * Unlike [skipFailureIf], this also drops all [Success] elements.
 *
 * @see skipFailureIf to drop specific failures while keeping successes.
 * @see filterIsSuccess
 */
public inline fun <E> Flow<DataResult<*, E>>.filterIsFailure(
    crossinline predicate: suspend (error: E) -> Boolean,
): Flow<Failure<Nothing, E>> {
    return filterIsFailure().filter { predicate(it.error) }
}

/**
 * Drops [Success] elements whose value matches [predicate].
 *
 * Useful when certain successful values should be ignored (such as empty
 * snapshots or stale entries) without suppressing error notifications.
 *
 * - All [Failure] elements pass through unchanged.
 *
 * ```kotlin
 * val nonEmpty: Flow<DataResult<List<Item>, ApiError>> =
 *     itemsFlow.skipSuccessIf { it.isEmpty() }
 * ```
 *
 * @see skipFailureIf
 * @see filterIsSuccess
 */
public inline fun <T, E> Flow<DataResult<T, E>>.skipSuccessIf(
    crossinline predicate: suspend (value: T) -> Boolean,
): Flow<DataResult<T, E>> {
    return filter { it.isFailure() || !predicate(it.value) }
}

/**
 * Drops [Failure] elements whose error matches [predicate].
 *
 * Useful for suppressing transient or non-fatal errors (such as cache misses)
 * while letting successes and other failures continue downstream.
 *
 * - All [Success] elements pass through unchanged.
 *
 * ```kotlin
 * val visible: Flow<DataResult<User, AppError>> =
 *     userFlow.skipFailureIf { it is AppError.CacheMiss }
 * ```
 *
 * @see skipSuccessIf
 * @see filterIsFailure
 */
public inline fun <T, E> Flow<DataResult<T, E>>.skipFailureIf(
    crossinline predicate: suspend (error: E) -> Boolean,
): Flow<DataResult<T, E>> {
    return filter { it.isSuccess() || !predicate(it.error) }
}
//endregion

//region Extractions
/**
 * Emits the values of all [Success] elements, dropping failures.
 *
 * - Preserves `null` values when [T] is nullable.
 *
 * ```kotlin
 * val users: Flow<User> = userFlow.values()
 * ```
 *
 * @see errors
 * @see valuesOrDefault
 * @see valuesOrElse
 */
public fun <T> Flow<DataResult<T, *>>.values(): Flow<T> =
    filterIsSuccess().map { it.value }

/**
 * Emits the errors of all [Failure] elements, dropping successes.
 *
 * - Preserves `null` errors when [E] is nullable.
 *
 * ```kotlin
 * val alerts: Flow<ApiError> = userFlow.errors()
 * ```
 *
 * @see values
 * @see filterIsFailure
 */
public fun <E> Flow<DataResult<*, E>>.errors(): Flow<E> =
    filterIsFailure().map { it.error }

/**
 * Emits each [Success] value, or [defaultValue] for each [Failure].
 *
 * [defaultValue] is evaluated once eagerly; use [valuesOrElse]
 * to compute a fallback per failure or inspect the error.
 *
 * ```kotlin
 * val items: Flow<List<Item>> = itemsFlow.valuesOrDefault(emptyList())
 * ```
 *
 * @see valuesOrElse
 * @see values
 */
public fun <R, T : R, E> Flow<DataResult<T, E>>.valuesOrDefault(
    defaultValue: R,
): Flow<R> = map { result ->
    result.getOrDefault(defaultValue)
}

/**
 * Emits each [Success] value, or a fallback computed from each [Failure] error via [onFailure].
 *
 * Unlike [valuesOrDefault], [onFailure] is only called on [Failure] emissions,
 * can suspend, and receives the typed error [E].
 *
 * ```kotlin
 * val names: Flow<String> = userFlow.valuesOrElse { error ->
 *     when (error) {
 *         UserError.Offline -> "Guest (offline)"
 *         UserError.NotFound -> "Unknown"
 *     }
 * }
 * ```
 *
 * @see valuesOrDefault
 * @see foldResult
 */
public inline fun <R, T : R, E> Flow<DataResult<T, E>>.valuesOrElse(
    crossinline onFailure: suspend (error: E) -> R,
): Flow<R> = map { result ->
    result.getOrElse { onFailure(it) }
}

/**
 * Maps each element using [onSuccess] for [Success] values
 * and [onFailure] for [Failure] errors.
 *
 * Useful at UI or stream boundaries where a `Flow<DataResult<T, E>>`
 * is reduced into a single output type [R] (such as a screen state).
 *
 * ```kotlin
 * val uiStates: Flow<UiState> = userFlow.foldResult(
 *     onSuccess = { UiState.Content(it) },
 *     onFailure = { UiState.Error(it) },
 * )
 * ```
 *
 * @see valuesOrElse when only failures need a fallback.
 */
public inline fun <R, T, E> Flow<DataResult<T, E>>.foldResult(
    crossinline onSuccess: suspend (value: T) -> R,
    crossinline onFailure: suspend (error: E) -> R,
): Flow<R> = map { result ->
    result.fold(
        onSuccess = { onSuccess(it) },
        onFailure = { onFailure(it) },
    )
}
//endregion

//region Transformations
/**
 * Flattens each nested [DataResult] emission into a single level,
 * preserving either the inner result or the outer [Failure].
 *
 * Both inner error type [E1] and outer error type [E2]
 * are widened to their common supertype [F].
 *
 * ```kotlin
 * val flat: Flow<DataResult<User, AppError>> = nestedFlow.flattenResult()
 * ```
 */
public fun <T, E1, E2, F> Flow<DataResult<DataResult<T, E1>, E2>>.flattenResult(
): Flow<DataResult<T, F>> where E1 : F, E2 : F = map { result -> result.flatten() }
//endregion

//region Side effects
/**
 * Runs [action] on each [Success] value
 * before emitting the original [DataResult] downstream.
 *
 * Intended for side effects like logging, analytics, or caching
 * inside a flow pipeline without modifying emitted elements.
 *
 * ```kotlin
 * userFlow
 *     .onEachSuccess { cache.put(it.id, it) }
 *     .onEachFailure { logger.warn("Failed: $it") }
 * ```
 *
 * @see onEachFailure
 */
public inline fun <T, E> Flow<DataResult<T, E>>.onEachSuccess(
    crossinline action: suspend Success<T, E>.(value: T) -> Unit,
): Flow<DataResult<T, E>> = onEach { result ->
    result.onSuccess { action(it) }
}

/**
 * Runs [action] on each [Failure] error
 * before emitting the original [DataResult] downstream.
 *
 * Intended for side effects like error logging or metrics reporting
 * inside a flow pipeline without modifying emitted elements.
 *
 * ```kotlin
 * userFlow
 *     .onEachFailure { metrics.recordError(it) }
 *     .onEachSuccess { cache.put(it.id, it) }
 * ```
 *
 * @see onEachSuccess
 */
public inline fun <T, E> Flow<DataResult<T, E>>.onEachFailure(
    crossinline action: suspend Failure<T, E>.(error: E) -> Unit,
): Flow<DataResult<T, E>> = onEach { result ->
    result.onFailure { action(it) }
}
//endregion

//region Terminal
/**
 * Returns `true` if at least one emitted element is a [Success].
 *
 * Useful when probing multiple fallback sources or mirrors, and you only need
 * confirmation that at least one succeeded. Cancels upstream on the first
 * [Success], and returns `false` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val reachable = endpoints.asFlow().map(::ping).anySuccess()
 * if (reachable) startSync()
 * ```
 *
 * @see allSuccess
 * @see noneSuccess
 * @see anyFailure
 */
@ExperimentalDataResultApi
public suspend fun Flow<DataResult<*, *>>.anySuccess(): Boolean =
    any { it.isSuccess() }

/**
 * Returns `true` if any emitted [Success] value matches [predicate].
 *
 * Useful for checking whether a stream of results contains at least one
 * qualifying item while ignoring failures. Cancels upstream on the first match,
 * and returns `false` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val hasInStock = warehouseChecks.anySuccess { it.availableCount > 0 }
 * if (hasInStock) enableCheckout()
 * ```
 *
 * @see anySuccess
 * @see allSuccess
 * @see noneSuccess
 */
@ExperimentalDataResultApi
public suspend fun <T> Flow<DataResult<T, *>>.anySuccess(
    predicate: suspend (value: T) -> Boolean,
): Boolean = any { it.isSuccess() && predicate(it.value) }

/**
 * Returns `true` if at least one emitted element is a [Failure].
 *
 * Useful for flagging partial failures in a batch operation as soon as the
 * first error occurs. Cancels upstream on the first [Failure], and returns
 * `false` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val hadErrors = uploadAttachments(files).anyFailure()
 * if (hadErrors) showRetryBanner()
 * ```
 *
 * @see allFailure
 * @see noneFailure
 * @see anySuccess
 */
@ExperimentalDataResultApi
public suspend fun Flow<DataResult<*, *>>.anyFailure(): Boolean =
    any { it.isFailure() }

/**
 * Returns `true` if any emitted [Failure] error matches [predicate].
 *
 * Useful for catching critical errors in a stream (such as an expired session)
 * without waiting for remaining emissions. Cancels upstream on the first match,
 * and returns `false` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val needsReauth = syncFlow.anyFailure { it is ApiError.Unauthorized }
 * if (needsReauth) router.openLogin()
 * ```
 *
 * @see anyFailure
 * @see allFailure
 * @see noneFailure
 */
@ExperimentalDataResultApi
public suspend fun <E> Flow<DataResult<*, E>>.anyFailure(
    predicate: suspend (error: E) -> Boolean,
): Boolean = any { it.isFailure() && predicate(it.error) }

/**
 * Returns `true` if every emitted element is a [Success].
 *
 * Useful for checking that a batch upload or sync finished without errors.
 * Cancels upstream on the first [Failure], and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val uploaded = uploadAttachments(files).allSuccess()
 * if (uploaded) draftRepository.markSent(draftId)
 * ```
 *
 * @see anySuccess
 * @see noneSuccess
 * @see noneFailure
 */
@ExperimentalDataResultApi
public suspend fun Flow<DataResult<*, *>>.allSuccess(): Boolean =
    all { it.isSuccess() }

/**
 * Returns `true` if every emitted element is a [Success] whose value matches [predicate].
 *
 * Useful for verifying that all steps succeeded and every resulting item
 * satisfies a required invariant. Cancels upstream on the first [Failure]
 * or non-matching value, and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val readyToPublish = assetChecks.allSuccess { it.isValidated }
 * if (readyToPublish) releaseService.publish(releaseId)
 * ```
 *
 * @see allSuccess
 * @see anySuccess
 * @see noneSuccess
 */
@ExperimentalDataResultApi
public suspend fun <T> Flow<DataResult<T, *>>.allSuccess(
    predicate: suspend (value: T) -> Boolean,
): Boolean = all { it.isSuccess() && predicate(it.value) }

/**
 * Returns `true` if every emitted element is a [Failure].
 *
 * Useful for detecting when every mirror, cache, or retry attempt failed.
 * Cancels upstream on the first [Success], and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val allMirrorsDown = mirrorUrls.asFlow().map(::ping).allFailure()
 * if (allMirrorsDown) showOfflineBanner()
 * ```
 *
 * @see anyFailure
 * @see noneFailure
 * @see allSuccess
 */
@ExperimentalDataResultApi
public suspend fun Flow<DataResult<*, *>>.allFailure(): Boolean =
    all { it.isFailure() }

/**
 * Returns `true` if every emitted element is a [Failure] whose error matches [predicate].
 *
 * Useful for checking whether every attempt failed for the same recoverable
 * reason before scheduling an automatic retry. Cancels upstream on the first
 * [Success] or non-matching error, and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val onlyTransient = attemptsFlow.allFailure { it.isRetryable }
 * if (onlyTransient) scheduler.enqueueRetry(jobId)
 * ```
 *
 * @see allFailure
 * @see anyFailure
 * @see noneFailure
 */
@ExperimentalDataResultApi
public suspend fun <E> Flow<DataResult<*, E>>.allFailure(
    predicate: suspend (error: E) -> Boolean,
): Boolean = all { it.isFailure() && predicate(it.error) }

/**
 * Returns `true` if no emitted element is a [Success].
 *
 * Useful for confirming that none of the tried sources produced a value
 * before falling back to local defaults. Cancels upstream on the first [Success],
 * and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val nothingLoaded = cacheSources.asFlow().map(::read).noneSuccess()
 * if (nothingLoaded) seedDefaultConfig()
 * ```
 *
 * @see anySuccess
 * @see allSuccess
 * @see allFailure
 */
@ExperimentalDataResultApi
public suspend fun Flow<DataResult<*, *>>.noneSuccess(): Boolean =
    none { it.isSuccess() }

/**
 * Returns `true` if no emitted [Success] value matches [predicate].
 *
 * Useful for ensuring no loaded item violates a rule while ignoring failures.
 * Cancels upstream on the first match, and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val noExpiredTokens = sessionChecks.noneSuccess { it.isExpired }
 * if (noExpiredTokens) proceedWithCheckout()
 * ```
 *
 * @see noneSuccess
 * @see anySuccess
 * @see allSuccess
 */
@ExperimentalDataResultApi
public suspend fun <T> Flow<DataResult<T, *>>.noneSuccess(
    predicate: suspend (value: T) -> Boolean,
): Boolean = none { it.isSuccess() && predicate(it.value) }

/**
 * Returns `true` if no emitted element is a [Failure].
 *
 * Useful for confirming a migration or validation stream completed cleanly
 * without any errors. Cancels upstream on the first [Failure], and returns
 * `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val cleanMigration = migrateRecords().noneFailure()
 * if (cleanMigration) preferences.markMigrated()
 * ```
 *
 * @see anyFailure
 * @see allFailure
 * @see allSuccess
 */
@ExperimentalDataResultApi
public suspend fun Flow<DataResult<*, *>>.noneFailure(): Boolean =
    none { it.isFailure() }

/**
 * Returns `true` if no emitted [Failure] error matches [predicate].
 *
 * Useful when minor or transient errors are acceptable as long as no fatal
 * error occurred during the stream. Cancels upstream on the first match,
 * and returns `true` for an empty flow.
 *
 * Requires opting into [ExperimentalDataResultApi] while terminal `Flow`
 * predicate semantics and naming are being finalized.
 *
 * ```kotlin
 * val noFatalErrors = syncFlow.noneFailure { it is SyncError.CorruptedData }
 * if (noFatalErrors) commitSyncCheckpoint()
 * ```
 *
 * @see noneFailure
 * @see anyFailure
 * @see allFailure
 */
@ExperimentalDataResultApi
public suspend fun <E> Flow<DataResult<*, E>>.noneFailure(
    predicate: suspend (error: E) -> Boolean,
): Boolean = none { it.isFailure() && predicate(it.error) }
//endregion
