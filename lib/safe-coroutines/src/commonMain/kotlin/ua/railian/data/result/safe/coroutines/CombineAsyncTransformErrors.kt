package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.errors
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.safe.buildCatching
import ua.railian.data.result.success
import ua.railian.data.result.values

//region combineAsyncCatching
/**
 * Executes [result1] and [result2] concurrently inside a [coroutineScope], waits for all blocks
 * to complete, and combines either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues].
 *
 * Any non-cancellation [Throwable] thrown by any block immediately cancels siblings and is
 * mapped via [handleException]; exceptions thrown by [transformErrors] or [transformValues]
 * are also mapped via [handleException].
 */
public suspend fun <R, F, T1, T2, E> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { v1, v2 -> success(transformValues(v1, v2)) },
)

/**
 * Executes [result1], [result2], and [result3] concurrently inside a [coroutineScope], waits for
 * all blocks to complete, and combines either all accumulated errors with [transformErrors]
 * or all successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T1, T2, T3, E> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { v1, v2, v3 -> success(transformValues(v1, v2, v3)) },
)

/**
 * Executes [result1]..[result4] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and combines either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, E> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3, T4) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { v1, v2, v3, v4 -> success(transformValues(v1, v2, v3, v4)) },
)

/**
 * Executes [result1]..[result5] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and combines either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3, T4, T5) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    result5 = result5,
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { v1, v2, v3, v4, v5 -> success(transformValues(v1, v2, v3, v4, v5)) },
)

/**
 * Executes [result1]..[result6] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and combines either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.combineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    result5 = result5,
    result6 = result6,
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { v1, v2, v3, v4, v5, v6 ->
        success(transformValues(v1, v2, v3, v4, v5, v6))
    },
)

/**
 * Executes all [results] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and combines either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T, E> Factory.combineAsyncCatching(
    results: Iterable<suspend () -> DataResult<T, E>>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    results = results,
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { values -> success(transformValues(values)) },
)

/**
 * Executes all [results] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and combines either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T, E> Factory.combineAsyncCatching(
    vararg results: suspend () -> DataResult<T, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, F> = flatCombineAsyncCatching(
    results = results.asList(),
    handleException = handleException,
    transformErrors = { failure(transformErrors(it)) },
    transformValues = { values -> success(transformValues(values)) },
)
//endregion

//region flatCombineAsyncCatching
/**
 * Executes [result1] and [result2] concurrently inside a [coroutineScope], waits for all blocks
 * to complete, and maps either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T1, T2, E> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    coroutineScope {
        val deferred1 = async { result1() }
        val deferred2 = async { result2() }
        val result1 = deferred1.await()
        val result2 = deferred2.await()
        if (result1.isFailure() || result2.isFailure()) {
            Factory.transformErrors(listOf(result1, result2).errors())
        } else {
            Factory.transformValues(result1.value, result2.value)
        }
    }
}

/**
 * Executes [result1], [result2], and [result3] concurrently inside a [coroutineScope], waits for
 * all blocks to complete, and maps either all accumulated errors with [transformErrors] or all
 * successful values with [transformValues], catching non-cancellation exceptions via
 * [handleException].
 */
public suspend fun <R, F, T1, T2, T3, E> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    coroutineScope {
        val deferred1 = async { result1() }
        val deferred2 = async { result2() }
        val deferred3 = async { result3() }
        val result1 = deferred1.await()
        val result2 = deferred2.await()
        val result3 = deferred3.await()
        if (result1.isFailure() || result2.isFailure() || result3.isFailure()) {
            Factory.transformErrors(listOf(result1, result2, result3).errors())
        } else {
            Factory.transformValues(result1.value, result2.value, result3.value)
        }
    }
}

/**
 * Executes [result1]..[result4] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and maps either all accumulated errors with [transformErrors] or all successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, E> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    coroutineScope {
        val deferred1 = async { result1() }
        val deferred2 = async { result2() }
        val deferred3 = async { result3() }
        val deferred4 = async { result4() }
        val result1 = deferred1.await()
        val result2 = deferred2.await()
        val result3 = deferred3.await()
        val result4 = deferred4.await()
        if (
            result1.isFailure() || result2.isFailure() ||
            result3.isFailure() || result4.isFailure()
        ) {
            Factory.transformErrors(listOf(result1, result2, result3, result4).errors())
        } else {
            Factory.transformValues(
                result1.value, result2.value,
                result3.value, result4.value,
            )
        }
    }
}

/**
 * Executes [result1]..[result5] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and maps either all accumulated errors with [transformErrors] or all successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    coroutineScope {
        val deferred1 = async { result1() }
        val deferred2 = async { result2() }
        val deferred3 = async { result3() }
        val deferred4 = async { result4() }
        val deferred5 = async { result5() }
        val result1 = deferred1.await()
        val result2 = deferred2.await()
        val result3 = deferred3.await()
        val result4 = deferred4.await()
        val result5 = deferred5.await()
        if (
            result1.isFailure() || result2.isFailure() || result3.isFailure() ||
            result4.isFailure() || result5.isFailure()
        ) {
            Factory.transformErrors(listOf(result1, result2, result3, result4, result5).errors())
        } else {
            Factory.transformValues(
                result1.value, result2.value, result3.value,
                result4.value, result5.value,
            )
        }
    }
}

/**
 * Executes [result1]..[result6] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and maps either all accumulated errors with [transformErrors] or all successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.flatCombineAsyncCatching(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    coroutineScope {
        val deferred1 = async { result1() }
        val deferred2 = async { result2() }
        val deferred3 = async { result3() }
        val deferred4 = async { result4() }
        val deferred5 = async { result5() }
        val deferred6 = async { result6() }
        val result1 = deferred1.await()
        val result2 = deferred2.await()
        val result3 = deferred3.await()
        val result4 = deferred4.await()
        val result5 = deferred5.await()
        val result6 = deferred6.await()
        if (
            result1.isFailure() || result2.isFailure() || result3.isFailure() ||
            result4.isFailure() || result5.isFailure() || result6.isFailure()
        ) {
            Factory.transformErrors(
                listOf(result1, result2, result3, result4, result5, result6).errors(),
            )
        } else {
            Factory.transformValues(
                result1.value, result2.value, result3.value,
                result4.value, result5.value, result6.value,
            )
        }
    }
}

/**
 * Executes all [results] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and maps either all accumulated errors with [transformErrors] or all successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 */
public suspend fun <R, F, T, E> Factory.flatCombineAsyncCatching(
    results: Iterable<suspend () -> DataResult<T, E>>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = buildCatching(handleException = { handleException(it) }) {
    coroutineScope {
        val results = results.map { result -> async { result() } }.awaitAll()
        val errors = results.errors()
        if (errors.isNotEmpty()) {
            Factory.transformErrors(errors)
        } else {
            Factory.transformValues(results.values())
        }
    }
}

/**
 * Executes all [results] concurrently inside a [coroutineScope], waits for all blocks to
 * complete, and maps either all accumulated errors with [transformErrors] or all successful
 * values with [transformValues], catching non-cancellation exceptions via [handleException].
 */
public suspend fun <R, F, T, E> Factory.flatCombineAsyncCatching(
    vararg results: suspend () -> DataResult<T, E>,
    handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = flatCombineAsyncCatching(
    results = results.asList(),
    handleException = handleException,
    transformErrors = transformErrors,
    transformValues = transformValues,
)
//endregion
