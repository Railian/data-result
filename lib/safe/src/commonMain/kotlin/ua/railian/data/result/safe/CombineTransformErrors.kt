@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result.safe

import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.errors
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.success
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region combineCatching
/**
 * Combines [result1] and [result2] with [transformValues] when both succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * Useful when all failures should be collected together and either the value
 * combination or error aggregation may throw.
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * ```kotlin
 * val schedule: DataResult<Schedule, ScheduleError> =
 *     DataResult.combineCatching(
 *         result1 = dateInputResult,     // InputError.InvalidDate
 *         result2 = timezoneInputResult, // InputError.InvalidZone
 *         transformValues = { date, zone -> parseSchedule(date, zone) },
 *         transformErrors = { ScheduleError.InvalidInputs(it) },
 *         handleException = { failure(ScheduleError.ParseFailed(it)) },
 *     )
 * ```
 *
 * @see flatCombineCatching when value or error mapping itself returns a [DataResult].
 */
public inline fun <R, F, T1, T2, E> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        handleException = handleException,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2 ->
            success(transformValues(v1, v2))
        },
    )
}

/**
 * Combines [result1], [result2], and [result3] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, E> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        handleException = handleException,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2, v3 ->
            success(transformValues(v1, v2, v3))
        },
    )
}

/**
 * Combines [result1]..[result4] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3, T4) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        handleException = handleException,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2, v3, v4 ->
            success(transformValues(v1, v2, v3, v4))
        },
    )
}

/**
 * Combines [result1]..[result5] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3, T4, T5) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        handleException = handleException,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2, v3, v4, v5 ->
            success(transformValues(v1, v2, v3, v4, v5))
        },
    )
}

/**
 * Combines [result1]..[result6] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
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
}

/**
 * Combines all [results] with [transformValues] when all succeed;
 * otherwise aggregates all errors in iteration order with [transformErrors].
 *
 * For an empty iterable, [transformValues] is called with an empty list.
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see flatCombineCatching
 */
public inline fun <R, F, T, E> Factory.combineCatching(
    results: Iterable<DataResult<T, E>>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (List<T>) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        results = results,
        handleException = handleException,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { success(transformValues(it)) },
    )
}

/**
 * Combines all [results] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E> Factory.combineCatching(
    vararg results: DataResult<T, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: (List<E>) -> F,
    transformValues: (List<T>) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        results = results,
        handleException = handleException,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { success(transformValues(it)) },
    )
}
//endregion

//region flatCombineCatching
/**
 * Combines [result1] and [result2] into a [DataResult] with [transformValues] when both succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * Useful when combining values or mapping accumulated errors can both produce
 * a typed [DataResult] and throw. Both lambdas run with [Factory] in scope.
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see combineCatching when both lambdas return plain values and errors.
 */
public inline fun <R, F, T1, T2, E> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return buildCatching(handleException) {
        if (result1.isFailure() || result2.isFailure()) {
            val errors = listOf(result1, result2).errors()
            transformErrors(errors)
        } else {
            transformValues(result1.value, result2.value)
        }
    }
}

/**
 * Combines [result1], [result2], and [result3] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, E> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return buildCatching(handleException) {
        if (result1.isFailure() || result2.isFailure() || result3.isFailure()) {
            val errors = listOf(result1, result2, result3).errors()
            transformErrors(errors)
        } else {
            transformValues(result1.value, result2.value, result3.value)
        }
    }
}

/**
 * Combines [result1]..[result4] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return buildCatching(handleException) {
        if (
            result1.isFailure() || result2.isFailure() ||
            result3.isFailure() || result4.isFailure()
        ) {
            val errors = listOf(result1, result2, result3, result4).errors()
            transformErrors(errors)
        } else {
            transformValues(
                result1.value, result2.value,
                result3.value, result4.value,
            )
        }
    }
}

/**
 * Combines [result1]..[result5] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return buildCatching(handleException) {
        if (
            result1.isFailure() || result2.isFailure() || result3.isFailure() ||
            result4.isFailure() || result5.isFailure()
        ) {
            val errors = listOf(result1, result2, result3, result4, result5).errors()
            transformErrors(errors)
        } else {
            transformValues(
                result1.value, result2.value, result3.value,
                result4.value, result5.value,
            )
        }
    }
}

/**
 * Combines [result1]..[result6] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return buildCatching(handleException) {
        if (
            result1.isFailure() || result2.isFailure() || result3.isFailure() ||
            result4.isFailure() || result5.isFailure() || result6.isFailure()
        ) {
            val errors = listOf(result1, result2, result3, result4, result5, result6).errors()
            transformErrors(errors)
        } else {
            transformValues(
                result1.value, result2.value, result3.value,
                result4.value, result5.value, result6.value,
            )
        }
    }
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in iteration order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E> Factory.flatCombineCatching(
    results: Iterable<DataResult<T, E>>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return buildCatching(handleException) {
        val errors = mutableListOf<E>()
        val values = mutableListOf<T>()
        for (result in results) {
            when (result) {
                is DataResult.Success -> if (errors.isEmpty()) values.add(result.value)
                is DataResult.Failure -> errors.add(result.error)
            }
        }
        if (errors.isNotEmpty()) {
            transformErrors(errors)
        } else {
            transformValues(values)
        }
    }
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E> Factory.flatCombineCatching(
    vararg results: DataResult<T, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        results = results.toList(),
        handleException = handleException,
        transformErrors = transformErrors,
        transformValues = transformValues,
    )
}
//endregion
