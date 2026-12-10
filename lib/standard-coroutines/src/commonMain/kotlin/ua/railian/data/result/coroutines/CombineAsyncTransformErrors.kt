package ua.railian.data.result.coroutines

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.combine
import ua.railian.data.result.flatCombine

//region combineAsync
/**
 * Runs [result1] and [result2] concurrently, waits for both, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * Useful when every branch should run to completion so all errors can be reported
 * together (such as parallel server-side checks). To cancel remaining branches on
 * the first failure instead, use the overload without `transformErrors`.
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel the sibling coroutine.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 *
 * ```kotlin
 * val registration: DataResult<Account, RegistrationError> =
 *     DataResult.combineAsync(
 *         result1 = { checkEmailAvailable(email) },
 *         result2 = { checkUsernameAvailable(username) },
 *         transformErrors = { RegistrationError.Multiple(it) },
 *     ) { mail, name -> Account(mail, name) }
 * ```
 *
 * @see flatCombineAsync when value or error mapping itself returns a [DataResult].
 */
public suspend fun <R, F, T1, T2, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2) -> R,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    combine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2 -> transformValues(v1, v2) },
    )
}

/**
 * Runs [result1], [result2], and [result3] concurrently, waits for all, and combines either
 * their values with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3) -> R,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    combine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3 -> transformValues(v1, v2, v3) },
    )
}

/**
 * Runs [result1]..[result4] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3, T4) -> R,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    val deferred4 = async { result4() }
    combine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        result4 = deferred4.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3, v4 -> transformValues(v1, v2, v3, v4) },
    )
}

/**
 * Runs [result1]..[result5] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3, T4, T5) -> R,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    val deferred4 = async { result4() }
    val deferred5 = async { result5() }
    combine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        result4 = deferred4.await(),
        result5 = deferred5.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3, v4, v5 -> transformValues(v1, v2, v3, v4, v5) },
    )
}

/**
 * Runs [result1]..[result6] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    val deferred4 = async { result4() }
    val deferred5 = async { result5() }
    val deferred6 = async { result6() }
    combine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        result4 = deferred4.await(),
        result5 = deferred5.await(),
        result6 = deferred6.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3, v4, v5, v6 ->
            transformValues(v1, v2, v3, v4, v5, v6)
        },
    )
}

/**
 * Runs all [results] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * For an empty iterable, [transformValues] is called with an empty list.
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 *
 * ```kotlin
 * val report = DataResult.combineAsync(
 *     results = checks.map { check -> suspend { check.run() } },
 *     transformErrors = { HealthError.FailedChecks(it) },
 * ) { statuses -> HealthReport(statuses) }
 * ```
 *
 * @see flatCombineAsync
 */
public suspend fun <R, F, T, E> Factory.combineAsync(
    results: Iterable<suspend () -> DataResult<T, E>>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, F> = coroutineScope {
    val awaited = results.map { result -> async { result() } }.awaitAll()
    combine(
        results = awaited,
        transformErrors = { transformErrors(it) },
        transformValues = { transformValues(it) },
    )
}

/**
 * Runs all [results] concurrently, waits for all, and combines either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T, E> Factory.combineAsync(
    vararg results: suspend () -> DataResult<T, E>,
    transformErrors: suspend (List<E>) -> F,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, F> = combineAsync(
    results = results.asList(),
    transformErrors = transformErrors,
    transformValues = transformValues,
)
//endregion

//region flatCombineAsync
/**
 * Runs [result1] and [result2] concurrently, waits for both, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * Useful when combining values can itself fail, or when accumulated errors can
 * recover into a [DataResult.Success]. Both lambdas run with [Factory] in scope.
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel the sibling coroutine.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 *
 * @see combineAsync when both lambdas return plain values and errors.
 */
public suspend fun <R, F, T1, T2, E> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    flatCombine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2 -> transformValues(v1, v2) },
    )
}

/**
 * Runs [result1], [result2], and [result3] concurrently, waits for all, and maps either
 * their values with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, E> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    flatCombine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3 -> transformValues(v1, v2, v3) },
    )
}

/**
 * Runs [result1]..[result4] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, E> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    val deferred4 = async { result4() }
    flatCombine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        result4 = deferred4.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3, v4 -> transformValues(v1, v2, v3, v4) },
    )
}

/**
 * Runs [result1]..[result5] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    val deferred4 = async { result4() }
    val deferred5 = async { result5() }
    flatCombine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        result4 = deferred4.await(),
        result5 = deferred5.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3, v4, v5 -> transformValues(v1, v2, v3, v4, v5) },
    )
}

/**
 * Runs [result1]..[result6] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in argument order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> = coroutineScope {
    val deferred1 = async { result1() }
    val deferred2 = async { result2() }
    val deferred3 = async { result3() }
    val deferred4 = async { result4() }
    val deferred5 = async { result5() }
    val deferred6 = async { result6() }
    flatCombine(
        result1 = deferred1.await(),
        result2 = deferred2.await(),
        result3 = deferred3.await(),
        result4 = deferred4.await(),
        result5 = deferred5.await(),
        result6 = deferred6.await(),
        transformErrors = { transformErrors(it) },
        transformValues = { v1, v2, v3, v4, v5, v6 ->
            transformValues(v1, v2, v3, v4, v5, v6)
        },
    )
}

/**
 * Runs all [results] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T, E> Factory.flatCombineAsync(
    results: Iterable<suspend () -> DataResult<T, E>>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = coroutineScope {
    val awaited = results.map { result -> async { result() } }.awaitAll()
    flatCombine(
        results = awaited,
        transformErrors = { transformErrors(it) },
        transformValues = { transformValues(it) },
    )
}

/**
 * Runs all [results] concurrently, waits for all, and maps either their values
 * with [transformValues] or all errors in input order with [transformErrors].
 *
 * - **Wait-all:** a [DataResult.Failure] does not cancel sibling coroutines.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T, E> Factory.flatCombineAsync(
    vararg results: suspend () -> DataResult<T, E>,
    transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = flatCombineAsync(
    results = results.asList(),
    transformErrors = transformErrors,
    transformValues = transformValues,
)
//endregion
