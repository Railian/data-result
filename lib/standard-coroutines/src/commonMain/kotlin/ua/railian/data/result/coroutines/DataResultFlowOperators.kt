@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result.coroutines

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.DataResult.Success
import ua.railian.data.result.ExperimentalDataResultApi
import ua.railian.data.result.failure
import ua.railian.data.result.flatMap
import ua.railian.data.result.flatMapError
import ua.railian.data.result.fold
import ua.railian.data.result.map
import ua.railian.data.result.mapError
import ua.railian.data.result.recover
import ua.railian.data.result.transform
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region Factory
/**
 * Creates a cold [Flow] of [DataResult] values using a [DataResultFlowCollector] scope.
 *
 * Useful for multi-emission sources (such as cache-then-network or streaming updates)
 * where `emitSuccess(...)`, `emitFailure(...)`, and `emitAll(...)` keep emission code concise.
 *
 * ```kotlin
 * fun observeProfile(id: String): Flow<DataResult<Profile, ApiError>> =
 *     DataResult.buildFlow {
 *         cache.get(id)?.let { emitSuccess(it) }
 *         emit(remoteApi.fetchProfile(id))
 *     }
 * ```
 *
 * @see DataResultFlowCollector
 */
public inline fun <T, E> Factory.buildFlow(
    crossinline block: suspend DataResultFlowCollector<T, E>.() -> Unit
): Flow<DataResult<T, E>> {
    return flow {
        val collector = object : DataResultFlowCollector<T, E>,
            FlowCollector<DataResult<T, E>> by this {}
        block(collector)
    }
}
//endregion

//region Transformations
/**
 * Maps each [Success] value in the flow with [transform];
 * emits [Failure][DataResult.Failure] unchanged.
 *
 * Useful for pure, non-failing transformations (such as DTO-to-UI mapping)
 * over a stream of results. Use [flatMapResult] when each step can also fail.
 *
 * ```kotlin
 * val titles: Flow<DataResult<List<String>, ApiError>> =
 *     articlesFlow.mapResult { list -> list.map { it.title } }
 * ```
 *
 * @see flatMapResult
 * @see mapErrorResult
 */
public inline fun <R, T, E> Flow<DataResult<T, E>>.mapResult(
    crossinline transform: suspend (value: T) -> R,
): Flow<DataResult<R, E>> = map { result ->
    result.map { transform(it) }
}

/**
 * Maps each [Success] value in the flow into a new [DataResult] with [transform];
 * emits [Failure][DataResult.Failure] unchanged.
 *
 * Useful for chaining a suspending, fallible lookup after each successful emission.
 * [transform] runs with [Factory] in scope so `success(...)` and `failure(...)`
 * can be called directly.
 *
 * ```kotlin
 * val orders: Flow<DataResult<List<Order>, AppError>> =
 *     userFlow.flatMapResult { user -> orderRepo.fetchOrders(user.id) }
 * ```
 *
 * @see mapResult
 * @see flatMapErrorResult
 * @see flatMapLatestResultFlow when [transform] returns a [Flow].
 */
public inline fun <R, F, T, E : F> Flow<DataResult<T, E>>.flatMapResult(
    crossinline transform: suspend Factory.(value: T) -> DataResult<R, F>,
): Flow<DataResult<R, F>> = map { result ->
    result.flatMap { transform(it) }
}

/**
 * Maps each [Failure][DataResult.Failure] error in the flow with [transform];
 * emits [Success] unchanged.
 *
 * Useful at layer boundaries to adapt low-level stream errors
 * (such as network or database errors) into domain or UI error types.
 *
 * ```kotlin
 * val profileFlow: Flow<DataResult<Profile, ProfileError>> =
 *     remoteProfileFlow.mapErrorResult { ProfileError.Network(it) }
 * ```
 *
 * @see flatMapErrorResult
 * @see recoverResult
 */
public inline fun <F, T, E> Flow<DataResult<T, E>>.mapErrorResult(
    crossinline transform: suspend (error: E) -> F,
): Flow<DataResult<T, F>> = map { result ->
    result.mapError { transform(it) }
}

/**
 * Maps each [Failure][DataResult.Failure] error in the flow into a new [DataResult]
 * with [transform]; emits [Success] unchanged.
 *
 * Useful for fallback chains where recovery can itself fail — for example,
 * reading from a local cache whenever a remote emission fails.
 *
 * ```kotlin
 * val profileFlow: Flow<DataResult<Profile, AppError>> =
 *     remoteProfileFlow.flatMapErrorResult { localCache.readProfile(id) }
 * ```
 *
 * @see recoverResult when recovery always produces a value.
 * @see mapErrorResult
 */
public inline fun <R, F, T : R, E> Flow<DataResult<T, E>>.flatMapErrorResult(
    crossinline transform: suspend Factory.(error: E) -> DataResult<R, F>,
): Flow<DataResult<R, F>> = map { result ->
    result.flatMapError { transform(it) }
}

/**
 * Recovers each [Failure][DataResult.Failure] in the flow by mapping its error
 * to a [Success] value with [transform]; emits [Success] unchanged.
 *
 * Unlike [flatMapErrorResult], every emitted element is guaranteed to be a [Success].
 *
 * ```kotlin
 * val configs: Flow<Success<AppConfig, ConfigError>> =
 *     remoteConfigFlow.recoverResult { AppConfig.Default }
 * ```
 *
 * @see flatMapErrorResult when recovery may still fail.
 * @see valuesOrElse to unwrap directly to a `Flow<R>`.
 */
public inline fun <R, T : R, E> Flow<DataResult<T, E>>.recoverResult(
    crossinline transform: suspend (error: E) -> R,
): Flow<Success<R, E>> = map { result ->
    result.recover { transform(it) }
}

/**
 * Applies [transform] to each [DataResult] emission as a whole, with [Factory] in scope.
 *
 * Useful when each emission needs to be inspected or overridden regardless of
 * whether it is [Success] or [Failure][DataResult.Failure] — for example,
 * enforcing an external session check across a stream.
 *
 * ```kotlin
 * val guarded = profileFlow.transformResult { result ->
 *     if (session.isExpired) failure(AuthError.Expired) else result
 * }
 * ```
 *
 * @see foldResult to reduce emissions into a non-[DataResult] type.
 * @see flatMapResult
 */
public inline fun <R, F, T, E> Flow<DataResult<T, E>>.transformResult(
    crossinline transform: suspend Factory.(result: DataResult<T, E>) -> DataResult<R, F>,
): Flow<DataResult<R, F>> = map { result ->
    result.transform { transform(it) }
}

/**
 * Maps a [Success] value into a [Flow] of [DataResult] via [transform];
 * for a [Failure][DataResult.Failure], returns a single-element flow emitting that failure.
 *
 * Useful when an initial one-shot check (such as authentication or validation)
 * gates subscribing to a live [Flow]. Requires opting into
 * [ExperimentalDataResultApi] while `Flow`-switching operators are evaluated
 * for inclusion prior to `1.0.0`.
 *
 * ```kotlin
 * val updates: Flow<DataResult<Message, AppError>> =
 *     authenticate().flatMapToFlow { token -> chatSocket.observeMessages(token) }
 * ```
 *
 * @see flatMapLatestResultFlow
 * @see flatMap
 */
@ExperimentalDataResultApi
public inline fun <R, F, T, E : F> DataResult<T, E>.flatMapToFlow(
    transform: Factory.(value: T) -> Flow<DataResult<R, F>>,
): Flow<DataResult<R, F>> {
    contract { callsInPlace(transform, InvocationKind.AT_MOST_ONCE) }
    return fold(
        onFailure = { flowOf(Factory.failure(it)) },
        onSuccess = { Factory.transform(it) },
    )
}

/**
 * Switches to a new [Flow] produced by [transform] for each [Success] value;
 * emits each [Failure][DataResult.Failure] directly.
 *
 * Useful when a stream of selections or tokens drives a live subscription
 * (such as switching accounts or search queries) and stale inner streams
 * should be cancelled immediately. Requires opting into
 * [ExperimentalDataResultApi] while `Flow`-switching operators are evaluated
 * for inclusion prior to `1.0.0`.
 *
 * - Cancels the previous inner flow whenever a new upstream element arrives
 *   (including a [Failure][DataResult.Failure]).
 *
 * ```kotlin
 * val transactions: Flow<DataResult<List<Tx>, AppError>> =
 *     activeAccountFlow.flatMapLatestResultFlow { account ->
 *         txRepository.observeTransactions(account.id)
 *     }
 * ```
 *
 * @see flatMapToFlow
 * @see flatMapResult
 */
@ExperimentalDataResultApi
@OptIn(ExperimentalCoroutinesApi::class)
public inline fun <R, F, T, E : F> Flow<DataResult<T, E>>.flatMapLatestResultFlow(
    crossinline transform: suspend Factory.(value: T) -> Flow<DataResult<R, F>>,
): Flow<DataResult<R, F>> = flatMapLatest { result ->
    result.flatMapToFlow { transform(it) }
}
//endregion
