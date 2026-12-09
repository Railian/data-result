package ua.railian.data.result.coroutines

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.failure
import ua.railian.data.result.success

/**
 * [FlowCollector] specialized for emitting [DataResult] values
 * via helpers such as [emitSuccess], [emitFailure], and [emitAll].
 *
 * Used as the receiver scope of `DataResult.buildFlow` and `DataResult.buildFlowCatching`.
 *
 * @see emitSuccess
 * @see emitFailure
 * @see emitAllSuccess
 * @see emitAllFailure
 */
public interface DataResultFlowCollector<in T, in E>
    : FlowCollector<DataResult<T, E>>

/**
 * Emits [value] wrapped in a [Success][DataResult.Success].
 *
 * @see emitFailure
 * @see emitAllSuccess
 */
public suspend fun <T> DataResultFlowCollector<T, *>.emitSuccess(value: T) {
    emit(Factory.success(value))
}

/**
 * Emits [error] wrapped in a [Failure][DataResult.Failure].
 *
 * @see emitSuccess
 * @see emitAllFailure
 */
public suspend fun <E> DataResultFlowCollector<*, E>.emitFailure(error: E) {
    emit(Factory.failure(error))
}

/**
 * Collects [flow] and emits each value wrapped in a [Success][DataResult.Success].
 *
 * @see emitAllFailure
 * @see emitAll
 */
public suspend fun <T> DataResultFlowCollector<T, *>.emitAllSuccess(flow: Flow<T>) {
    emitAll(flow.map(Factory::success))
}

/**
 * Collects [flow] and emits each error wrapped in a [Failure][DataResult.Failure].
 *
 * @see emitAllSuccess
 * @see emitAll
 */
public suspend fun <E> DataResultFlowCollector<*, E>.emitAllFailure(flow: Flow<E>) {
    emitAll(flow.map(Factory::failure))
}

/**
 * Collects [flow], maps each element into a [DataResult] with [transform],
 * and emits the resulting [DataResult].
 *
 * [transform] runs with [Factory] in scope so `success(...)` and `failure(...)`
 * can be called without the `DataResult.` prefix.
 *
 * ```kotlin
 * emitAll(rawEvents) { event ->
 *     parse(event)?.let(::success)
 *         ?: failure(ParseError.Malformed(event))
 * }
 * ```
 *
 * @see emitAllSuccess
 * @see emitAllFailure
 */
public suspend inline fun <R, T, E> DataResultFlowCollector<R, E>.emitAll(
    flow: Flow<T>,
    crossinline transform: suspend Factory.(value: T) -> DataResult<R, E>,
) {
    emitAll(flow.map { Factory.transform(it) })
}
