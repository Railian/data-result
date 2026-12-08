@file:OptIn(InternalDataResultApi::class)

package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.InternalDataResultApi
import ua.railian.data.result.coroutines.failFastScope
import ua.railian.data.result.safe.buildCatching
import ua.railian.data.result.success

//region combineAsyncCatching
/**
 * Executes [result1] and [result2] concurrently inside a [coroutineScope] and combines their
 * successful values with [transformValues].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws a non-cancellation
 * [Throwable], all remaining sibling blocks are immediately cancelled. Any non-cancellation
 * [Throwable] thrown by any block or [transformValues] is mapped via [handleException].
 * [CancellationException] and any [Throwable] thrown by [handleException] are rethrown.
 */
public suspend fun <R, F, T1, T2, E : F> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (T1, T2) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    handleException = handleException,
    transformValues = { v1, v2 -> success(transformValues(v1, v2)) },
)

/**
 * Executes [result1], [result2], and [result3] concurrently inside a [coroutineScope] and combines
 * their successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T1, T2, T3, E : F> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (T1, T2, T3) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    handleException = handleException,
    transformValues = { v1, v2, v3 -> success(transformValues(v1, v2, v3)) },
)

/**
 * Executes [result1]..[result4] concurrently inside a [coroutineScope] and combines their
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T1, T2, T3, T4, E : F> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (T1, T2, T3, T4) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    handleException = handleException,
    transformValues = { v1, v2, v3, v4 -> success(transformValues(v1, v2, v3, v4)) },
)

/**
 * Executes [result1]..[result5] concurrently inside a [coroutineScope] and combines their
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E : F> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (T1, T2, T3, T4, T5) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    result5 = result5,
    handleException = handleException,
    transformValues = { v1, v2, v3, v4, v5 -> success(transformValues(v1, v2, v3, v4, v5)) },
)

/**
 * Executes [result1]..[result6] concurrently inside a [coroutineScope] and combines their
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E : F> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    result5 = result5,
    result6 = result6,
    handleException = handleException,
    transformValues = { v1, v2, v3, v4, v5, v6 ->
        success(transformValues(v1, v2, v3, v4, v5, v6))
    },
)

/**
 * Executes all [results] concurrently inside a [coroutineScope] and combines their successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T, E : F> Factory.combineAsyncCatching(
    results: Iterable<suspend () -> DataResult<T, E>>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    results = results,
    handleException = handleException,
    transformValues = { values -> success(transformValues(values)) },
)

/**
 * Executes all [results] concurrently inside a [coroutineScope] and combines their successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T, E : F> Factory.combineAsyncCatching(
    vararg results: suspend () -> DataResult<T, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    results = results.asList(),
    handleException = handleException,
    transformValues = { values -> success(transformValues(values)) },
)
//endregion

//region flatCombineAsyncCatching
/**
 * Executes [result1] and [result2] concurrently inside a [coroutineScope] and combines their
 * successful values into a [DataResult] with [transformValues], catching non-cancellation
 * exceptions via [handleException].
 *
 * Fail-fast: as soon as any block returns [DataResult.Failure] or throws, remaining sibling
 * blocks are immediately cancelled.
 */
public suspend fun <R, F, T1, T2, E : F> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    failFastScope {
        val deferred1 = async { result1().getOrFail() }
        val deferred2 = async { result2().getOrFail() }
        Factory.transformValues(deferred1.await(), deferred2.await())
    }
}

/**
 * Executes [result1], [result2], and [result3] concurrently inside a [coroutineScope] and combines
 * their successful values into a [DataResult] with [transformValues], catching non-cancellation
 * exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, E : F> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    failFastScope {
        val deferred1 = async { result1().getOrFail() }
        val deferred2 = async { result2().getOrFail() }
        val deferred3 = async { result3().getOrFail() }
        Factory.transformValues(deferred1.await(), deferred2.await(), deferred3.await())
    }
}

/**
 * Executes [result1]..[result4] concurrently inside a [coroutineScope] and combines their
 * successful values into a [DataResult] with [transformValues], catching non-cancellation
 * exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, E : F> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    failFastScope {
        val deferred1 = async { result1().getOrFail() }
        val deferred2 = async { result2().getOrFail() }
        val deferred3 = async { result3().getOrFail() }
        val deferred4 = async { result4().getOrFail() }
        Factory.transformValues(
            deferred1.await(), deferred2.await(),
            deferred3.await(), deferred4.await(),
        )
    }
}

/**
 * Executes [result1]..[result5] concurrently inside a [coroutineScope] and combines their
 * successful values into a [DataResult] with [transformValues], catching non-cancellation
 * exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E : F> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    failFastScope {
        val deferred1 = async { result1().getOrFail() }
        val deferred2 = async { result2().getOrFail() }
        val deferred3 = async { result3().getOrFail() }
        val deferred4 = async { result4().getOrFail() }
        val deferred5 = async { result5().getOrFail() }
        Factory.transformValues(
            deferred1.await(), deferred2.await(), deferred3.await(),
            deferred4.await(), deferred5.await(),
        )
    }
}

/**
 * Executes [result1]..[result6] concurrently inside a [coroutineScope] and combines their
 * successful values into a [DataResult] with [transformValues], catching non-cancellation
 * exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E : F> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    failFastScope {
        val deferred1 = async { result1().getOrFail() }
        val deferred2 = async { result2().getOrFail() }
        val deferred3 = async { result3().getOrFail() }
        val deferred4 = async { result4().getOrFail() }
        val deferred5 = async { result5().getOrFail() }
        val deferred6 = async { result6().getOrFail() }
        Factory.transformValues(
            deferred1.await(), deferred2.await(), deferred3.await(),
            deferred4.await(), deferred5.await(), deferred6.await(),
        )
    }
}

/**
 * Executes all [results] concurrently inside a [coroutineScope] and combines their successful
 * values into a [DataResult] with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T, E : F> Factory.flatCombineAsyncCatching(
    results: Iterable<suspend () -> DataResult<T, E>>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    failFastScope {
        val deferreds = results.map { result -> async { result().getOrFail() } }
        Factory.transformValues(deferreds.awaitAll())
    }
}

/**
 * Executes all [results] concurrently inside a [coroutineScope] and combines their successful
 * values into a [DataResult] with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T, E : F> Factory.flatCombineAsyncCatching(
    vararg results: suspend () -> DataResult<T, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = flatCombineAsyncCatching(
    results = results.asList(),
    handleException = handleException,
    transformValues = transformValues,
)
//endregion
