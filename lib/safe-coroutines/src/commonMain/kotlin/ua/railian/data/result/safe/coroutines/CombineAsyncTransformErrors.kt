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
 * Runs [result1] and [result2] concurrently, waits for both, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * Useful when every branch should run to completion so all typed failures can be
 * aggregated together, while still catching unexpected exceptions via [handleException].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel the sibling coroutine.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * ```kotlin
 * val account: DataResult<Account, RegistrationError> =
 *     DataResult.combineAsyncCatching(
 *         result1 = { checkEmailAvailable(email) },
 *         result2 = { checkUsernameAvailable(username) },
 *         transformValues = { mail, name -> Account(mail, name) },
 *         transformErrors = { RegistrationError.Multiple(it) },
 *         handleException = { failure(RegistrationError.Unexpected(it)) },
 *     )
 * ```
 *
 * @see flatCombineAsyncCatching when value or error mapping itself returns a [DataResult].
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
 * Runs [result1], [result2], and [result3] concurrently, waits for all, and combines either
 * their values with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1]..[result4] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1]..[result5] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1]..[result6] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs all [results] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * For an empty iterable, [transformValues] is called with an empty list.
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see flatCombineAsyncCatching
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
 * Runs all [results] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1] and [result2] concurrently, waits for both, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * Useful when combining values or mapping accumulated errors can both produce
 * a typed [DataResult] and throw. Both lambdas run with [Factory] in scope.
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel the sibling coroutine.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see combineAsyncCatching when both lambdas return plain values and errors.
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
 * Runs [result1], [result2], and [result3] concurrently, waits for all, and maps either
 * their values with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1]..[result4] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1]..[result5] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs [result1]..[result6] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs all [results] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
 * Runs all [results] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is mapped via [handleException]
 *   (as are exceptions from [transformErrors] or [transformValues]);
 *   rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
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
