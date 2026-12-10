@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result.safe

import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.isSuccess
import ua.railian.data.result.success
import ua.railian.data.result.toDataResult
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region Factory
/**
 * Runs [block] and wraps its return value in [DataResult.Success],
 * delegating any thrown exception to [handleException].
 *
 * Useful at boundaries with throwing APIs (network clients, parsers, file I/O)
 * to enter typed [DataResult] handling. [handleException] runs with [Factory]
 * in scope, so it can return a [DataResult.Failure] or recover into a [DataResult.Success].
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val user: DataResult<User, ApiError> =
 *     DataResult.runCatching(
 *         block = { api.fetchUser(id) },
 *         handleException = { failure(ApiError.Network(it)) },
 *     )
 * ```
 *
 * @see buildCatching when the block itself returns a [DataResult].
 */
public inline fun <R, F> Factory.runCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    block: () -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
    }
    return runCatchingCancellable(block)
        .toDataResult(handleException)
}

/**
 * Runs [block] up to `retryAttempts + 1` times and wraps the first successful value
 * in [DataResult.Success], delegating the final exception to [handleFinalException].
 *
 * Useful for retrying transient failures (such as flaky network or lock-contention
 * calls). Each call receives the 0-based `attempt` index (`0` for the initial try,
 * `1..retryAttempts` for retries); only the last thrown exception is passed to
 * [handleFinalException].
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   immediately without retrying.
 * - Rethrows any exception thrown by [handleFinalException].
 *
 * ```kotlin
 * val token: DataResult<Token, ApiError> =
 *     DataResult.runCatching(
 *         retryAttempts = 2,
 *         block = { attempt ->
 *             logger.debug("Token fetch attempt #$attempt")
 *             authApi.requestToken()
 *         },
 *         handleFinalException = { failure(ApiError.Unreachable(it)) },
 *     )
 * ```
 *
 * @throws IllegalArgumentException if [retryAttempts] is negative.
 * @see runCatching for a single-attempt version without retries.
 */
public inline fun <R, F> Factory.runCatching(
    retryAttempts: Int,
    handleFinalException: Factory.(Throwable) -> DataResult<R, F>,
    block: (attempt: Int) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleFinalException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(block, InvocationKind.UNKNOWN)
    }
    return runCatchingCancellable(retryAttempts, block)
        .toDataResult(handleFinalException)
}

/**
 * Runs [builder] with [Factory] in scope, delegating any thrown exception to [handleException].
 *
 * Useful when an operation mixes explicit typed failures (such as HTTP status checks)
 * with code that may throw unexpected exceptions (such as I/O or parsing failures).
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val user: DataResult<User, ApiError> =
 *     DataResult.buildCatching(
 *         builder = {
 *             val response = httpClient.get("/users/$id")
 *             when (response.status) {
 *                 200 -> success(response.body<User>())
 *                 404 -> failure(ApiError.NotFound)
 *                 else -> failure(ApiError.Http(response.status))
 *             }
 *         },
 *         handleException = { failure(ApiError.Network(it)) },
 *     )
 * ```
 *
 * @see runCatching when the block returns a plain value instead of a [DataResult].
 */
public inline fun <R, F> Factory.buildCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    builder: Factory.() -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(builder, InvocationKind.AT_MOST_ONCE)
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
    }
    return runCatchingCancellable { builder() }
        .getOrElse { handleException(it) }
}
//endregion

//region Transformations
/**
 * Maps a [DataResult.Success] value with [transform], delegating any exception thrown by
 * [transform] to [handleException]; returns [DataResult.Failure] unchanged.
 *
 * Useful for transforming a successful value with a throwing parser, decoder,
 * or formatter while keeping failures typed.
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val user: DataResult<User, ApiError> =
 *     rawJsonResult.mapCatching(
 *         transform = { raw -> json.decodeFromString<User>(raw) },
 *         handleException = { failure(ApiError.InvalidJson(it)) },
 *     )
 * ```
 *
 * @see flatMapCatching when [transform] itself returns a [DataResult].
 * @see mapErrorCatching
 */
public inline fun <R, F, T, E : F> DataResult<T, E>.mapCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transform: (value: T) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transform, InvocationKind.AT_MOST_ONCE)
    }
    return flatMapCatching(
        handleException = handleException,
        transform = { success(transform(it)) },
    )
}

/**
 * Maps a [DataResult.Success] value into a new [DataResult] with [transform],
 * delegating any exception thrown by [transform] to [handleException];
 * returns [DataResult.Failure] unchanged.
 *
 * Useful for chaining a next step that can both return a typed [DataResult.Failure]
 * and throw an exception (such as writing to a database or calling an external SDK).
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val saved: DataResult<User, StorageError> =
 *     validatedUser.flatMapCatching(
 *         transform = { user -> userDao.upsert(user) },
 *         handleException = { failure(StorageError.Io(it)) },
 *     )
 * ```
 *
 * @see mapCatching when [transform] returns a plain value.
 * @see flatMapErrorCatching
 */
public inline fun <R, F, T, E : F> DataResult<T, E>.flatMapCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transform: Factory.(value: T) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transform, InvocationKind.AT_MOST_ONCE)
    }
    @Suppress("UNCHECKED_CAST")
    return when {
        isFailure() -> this as DataResult<R, F>
        else -> runCatchingCancellable { Factory.transform(value) }
            .getOrElse { Factory.handleException(it) }
    }
}

/**
 * Maps a [DataResult.Failure] error with [transform], delegating any exception thrown by
 * [transform] to [handleException]; returns [DataResult.Success] unchanged.
 *
 * Useful when converting an error itself may throw — for example, decoding a
 * structured error body returned by a server.
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val result: DataResult<Order, DomainError> =
 *     rawResponse.mapErrorCatching(
 *         transform = { json.decodeFromString<DomainError>(it.body) },
 *         handleException = { failure(DomainError.Unknown(it)) },
 *     )
 * ```
 *
 * @see flatMapErrorCatching
 * @see recoverCatching
 */
public inline fun <R, F, T : R, E> DataResult<T, E>.mapErrorCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transform: (error: E) -> F,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transform, InvocationKind.AT_MOST_ONCE)
    }
    return flatMapErrorCatching(
        handleException = handleException,
        transform = { failure(transform(it)) },
    )
}

/**
 * Maps a [DataResult.Failure] error into a new [DataResult] with [transform],
 * delegating any exception thrown by [transform] to [handleException];
 * returns [DataResult.Success] unchanged.
 *
 * Useful for fallback operations that can both fail with a typed error and throw
 * (such as reading from disk or an encrypted cache when a remote request fails).
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val profile: DataResult<Profile, AppError> =
 *     remoteProfile.flatMapErrorCatching(
 *         transform = { diskCache.readProfile(id) },
 *         handleException = { failure(AppError.CacheCorrupted(it)) },
 *     )
 * ```
 *
 * @see recoverCatching when the fallback returns a plain value.
 * @see mapErrorCatching
 */
public inline fun <R, F, T : R, E> DataResult<T, E>.flatMapErrorCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transform: Factory.(error: E) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transform, InvocationKind.AT_MOST_ONCE)
    }
    @Suppress("UNCHECKED_CAST")
    return when {
        isSuccess() -> this as DataResult<R, F>
        else -> runCatchingCancellable { Factory.transform(error) }
            .getOrElse { Factory.handleException(it) }
    }
}

/**
 * Recovers from a [DataResult.Failure] by mapping its error to a [DataResult.Success] value
 * with [transform], delegating any exception thrown by [transform] to [handleException];
 * returns [DataResult.Success] unchanged.
 *
 * Unlike non-catching `recover`, this returns [DataResult] because [handleException]
 * may still produce a [DataResult.Failure] if [transform] throws.
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val config: DataResult<AppConfig, ConfigError> =
 *     remoteConfig.recoverCatching(
 *         transform = { loadBundledConfigFile() },
 *         handleException = { failure(ConfigError.FallbackFailed(it)) },
 *     )
 * ```
 *
 * @see flatMapErrorCatching when recovery returns a [DataResult].
 * @see mapErrorCatching
 */
public inline fun <R, F, T : R, E> DataResult<T, E>.recoverCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transform: (error: E) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transform, InvocationKind.AT_MOST_ONCE)
    }
    return flatMapErrorCatching(
        handleException = handleException,
        transform = { success(transform(it)) },
    )
}

/**
 * Applies [transform] to this [DataResult] as a whole with [Factory] in scope,
 * delegating any exception thrown by [transform] to [handleException].
 *
 * Useful when an operation needs to inspect or override the entire [DataResult]
 * regardless of whether it succeeded or failed, while calling code that may throw.
 *
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val profile = fetchProfile(id).transformCatching(
 *     transform = { result ->
 *         if (tokenStore.isSessionExpired()) {
 *             failure(AuthError.Expired)
 *         } else {
 *             result
 *         }
 *     },
 *     handleException = { failure(AuthError.SessionCheckFailed(it)) },
 * )
 * ```
 *
 * @see flatMapCatching
 */
public inline fun <R, F, T, E> DataResult<T, E>.transformCatching(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transform: Factory.(result: DataResult<T, E>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transform, InvocationKind.AT_MOST_ONCE)
    }
    return runCatchingCancellable { Factory.transform(this) }
        .getOrElse { Factory.handleException(it) }
}
//endregion
