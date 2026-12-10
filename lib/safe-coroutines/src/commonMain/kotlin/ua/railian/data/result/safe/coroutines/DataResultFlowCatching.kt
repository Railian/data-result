package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.coroutines.DataResultFlowCollector
import ua.railian.data.result.safe.flatMapCatching
import ua.railian.data.result.safe.flatMapErrorCatching
import ua.railian.data.result.safe.mapCatching
import ua.railian.data.result.safe.mapErrorCatching
import ua.railian.data.result.safe.recoverCatching
import ua.railian.data.result.safe.transformCatching
import kotlin.coroutines.cancellation.CancellationException

//region Factory
/**
 * Creates a cold [Flow] of [DataResult] values via [DataResultFlowCollector],
 * catching upstream exceptions from [block] and emitting the result of [handleException].
 *
 * Useful for multi-emission sources (such as cache-then-network or streaming APIs)
 * that call throwing code and should emit a typed [DataResult] instead of
 * terminating the stream with an exception.
 *
 * - **Exception transparency:** downstream collector exceptions are never caught.
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * fun observeProfile(id: String): Flow<DataResult<Profile, ApiError>> =
 *     DataResult.buildFlowCatching(
 *         block = {
 *             diskCache.read(id)?.let { emitSuccess(it) }
 *             emitSuccess(remoteApi.fetchProfile(id))
 *         },
 *         handleException = { failure(ApiError.Network(it)) },
 *     )
 * ```
 *
 * @see DataResultFlowCollector
 */
public inline fun <T, E> Factory.buildFlowCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<T, E>,
    crossinline block: suspend DataResultFlowCollector<T, E>.() -> Unit,
): Flow<DataResult<T, E>> = flow {
    val collector = object : DataResultFlowCollector<T, E>,
        FlowCollector<DataResult<T, E>> by this {}
    block(collector)
}.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(Factory.handleException(throwable))
}
//endregion

//region Transformations
/**
 * Maps each [DataResult.Success] value in the flow with [transform],
 * delegating exceptions from [transform] to [handleException];
 * emits [DataResult.Failure] unchanged.
 *
 * Useful for applying a throwing parser or decoder to each successful emission
 * without breaking the stream.
 *
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * val users: Flow<DataResult<User, ApiError>> =
 *     rawJsonFlow.mapResultCatching(
 *         transform = { raw -> json.decodeFromString<User>(raw) },
 *         handleException = { failure(ApiError.InvalidJson(it)) },
 *     )
 * ```
 *
 * @see flatMapResultCatching
 * @see mapErrorResultCatching
 */
public inline fun <R, F, T, E : F> Flow<DataResult<T, E>>.mapResultCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transform: suspend (value: T) -> R,
): Flow<DataResult<R, F>> = map { result ->
    result.mapCatching(
        handleException = { handleException(it) },
        transform = { transform(it) },
    )
}

/**
 * Maps each [DataResult.Success] value in the flow into a new [DataResult] with [transform],
 * delegating exceptions from [transform] to [handleException];
 * emits [DataResult.Failure] unchanged.
 *
 * Useful for chaining a suspending step that can both return a typed [DataResult.Failure]
 * and throw an exception (such as persisting each emission to a database).
 *
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * val saved: Flow<DataResult<Order, StorageError>> =
 *     ordersFlow.flatMapResultCatching(
 *         transform = { order -> orderDao.upsert(order) },
 *         handleException = { failure(StorageError.Io(it)) },
 *     )
 * ```
 *
 * @see mapResultCatching
 * @see flatMapErrorResultCatching
 */
public inline fun <R, F, T, E : F> Flow<DataResult<T, E>>.flatMapResultCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transform: suspend Factory.(value: T) -> DataResult<R, F>,
): Flow<DataResult<R, F>> = map { result ->
    result.flatMapCatching(
        handleException = { handleException(it) },
        transform = { transform(it) },
    )
}

/**
 * Maps each [DataResult.Failure] error in the flow with [transform],
 * delegating exceptions from [transform] to [handleException];
 * emits [DataResult.Success] unchanged.
 *
 * Useful when translating stream errors can itself throw (such as decoding
 * a structured server error payload).
 *
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * val domainFlow = rawResponses.mapErrorResultCatching(
 *     transform = { err -> json.decodeFromString<DomainError>(err.body) },
 *     handleException = { failure(DomainError.Unknown(it)) },
 * )
 * ```
 *
 * @see flatMapErrorResultCatching
 * @see recoverResultCatching
 */
public inline fun <R, F, T : R, E> Flow<DataResult<T, E>>.mapErrorResultCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transform: suspend (error: E) -> F,
): Flow<DataResult<R, F>> = map { result ->
    result.mapErrorCatching(
        handleException = { handleException(it) },
        transform = { transform(it) },
    )
}

/**
 * Maps each [DataResult.Failure] error in the flow into a new [DataResult] with [transform],
 * delegating exceptions from [transform] to [handleException];
 * emits [DataResult.Success] unchanged.
 *
 * Useful for fallback lookups that can both fail with a typed error and throw
 * (such as reading from disk cache whenever a remote emission fails).
 *
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * val profiles = remoteProfileFlow.flatMapErrorResultCatching(
 *     transform = { diskCache.readProfile(id) },
 *     handleException = { failure(AppError.CacheCorrupted(it)) },
 * )
 * ```
 *
 * @see recoverResultCatching
 * @see mapErrorResultCatching
 */
public inline fun <R, F, T : R, E> Flow<DataResult<T, E>>.flatMapErrorResultCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transform: suspend Factory.(error: E) -> DataResult<R, F>,
): Flow<DataResult<R, F>> = map { result ->
    result.flatMapErrorCatching(
        handleException = { handleException(it) },
        transform = { transform(it) },
    )
}

/**
 * Recovers each [DataResult.Failure] in the flow by mapping its error to a
 * [DataResult.Success] value with [transform], delegating exceptions from [transform]
 * to [handleException]; emits [DataResult.Success] unchanged.
 *
 * Unlike non-catching `recoverResult`, emissions remain [DataResult] because
 * [handleException] may still produce a [DataResult.Failure] if [transform] throws.
 *
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * val configs = remoteConfigFlow.recoverResultCatching(
 *     transform = { loadBundledConfigFile() },
 *     handleException = { failure(ConfigError.FallbackFailed(it)) },
 * )
 * ```
 *
 * @see flatMapErrorResultCatching
 * @see mapErrorResultCatching
 */
public inline fun <R, F, T : R, E> Flow<DataResult<T, E>>.recoverResultCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transform: suspend (error: E) -> R,
): Flow<DataResult<R, F>> = map { result ->
    result.recoverCatching(
        handleException = { handleException(it) },
        transform = { transform(it) },
    )
}

/**
 * Applies [transform] to each [DataResult] emission as a whole with [Factory] in scope,
 * delegating exceptions from [transform] to [handleException].
 *
 * Useful when each emission needs to be inspected or overridden regardless of
 * whether it succeeded or failed, while calling suspending code that may throw.
 *
 * - Rethrows [CancellationException] and any exception thrown by [handleException].
 *
 * ```kotlin
 * val guarded = profileFlow.transformResultCatching(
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
 * @see flatMapResultCatching
 */
public inline fun <R, F, T, E> Flow<DataResult<T, E>>.transformResultCatching(
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transform: suspend Factory.(DataResult<T, E>) -> DataResult<R, F>,
): Flow<DataResult<R, F>> = map { result ->
    result.transformCatching(
        handleException = { handleException(it) },
        transform = { transform(it) },
    )
}
//endregion
