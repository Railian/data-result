@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result

import ua.railian.data.result.DataResult.Factory
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region combine
/**
 * Combines [result1] and [result2] with [transformValues] when both succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * Useful for form validation or multi-field checks where every failure should
 * be reported together instead of stopping at the first error.
 *
 * ```kotlin
 * val credentials: DataResult<Credentials, FormError> =
 *     DataResult.combine(
 *         result1 = validateEmail(email),       // FieldError.InvalidEmail
 *         result2 = validatePassword(password), // FieldError.WeakPassword
 *         transformErrors = { FormError.ValidationFailed(it) },
 *     ) { validEmail, validPassword ->
 *         Credentials(validEmail, validPassword)
 *     }
 * ```
 *
 * @see flatCombine when value or error mapping itself returns a [DataResult].
 */
public inline fun <R, F, T1, T2, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2 ->
            success(transformValues(v1, v2))
        },
    )
}

/**
 * Combines [result1], [result2], and [result3] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2, v3 ->
            success(transformValues(v1, v2, v3))
        },
    )
}

/**
 * Combines [result1]..[result4] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3, T4) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2, v3, v4 ->
            success(transformValues(v1, v2, v3, v4))
        },
    )
}

/**
 * Combines [result1]..[result5] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3, T4, T5) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { v1, v2, v3, v4, v5 ->
            success(transformValues(v1, v2, v3, v4, v5))
        },
    )
}

/**
 * Combines [result1]..[result6] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    transformErrors: (List<E>) -> F,
    transformValues: (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        result6 = result6,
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
 * ```kotlin
 * val batch: DataResult<List<Record>, ImportError> = DataResult.combine(
 *     results = parsedRows,
 *     transformErrors = { ImportError.InvalidRows(it) },
 * ) { rows -> rows }
 * ```
 *
 * @see flatCombine
 */
public inline fun <R, F, T, E> Factory.combine(
    results: Iterable<DataResult<T, E>>,
    transformErrors: (List<E>) -> F,
    transformValues: (List<T>) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        results = results,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { success(transformValues(it)) },
    )
}

/**
 * Combines all [results] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 */
public inline fun <R, F, T, E> Factory.combine(
    vararg results: DataResult<T, E>,
    transformErrors: (List<E>) -> F,
    transformValues: (List<T>) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        results = results,
        transformErrors = { failure(transformErrors(it)) },
        transformValues = { success(transformValues(it)) },
    )
}
//endregion

//region flatCombine
/**
 * Combines [result1] and [result2] into a [DataResult] with [transformValues] when both succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * Useful when combining values may itself fail, or when a failure list may be
 * turned into a fallback [DataResult.Success]. Both lambdas run with [Factory] in scope.
 *
 * ```kotlin
 * val form: DataResult<SignUpData, FormError> = DataResult.flatCombine(
 *     result1 = validateEmail(email),
 *     result2 = validatePassword(password),
 *     transformErrors = { failure(FormError.Multiple(it)) },
 * ) { validEmail, validPassword ->
 *     if (isReserved(validEmail)) failure(FormError.ReservedEmail)
 *     else success(SignUpData(validEmail, validPassword))
 * }
 * ```
 *
 * @see combine when both lambdas return plain values and errors.
 */
public inline fun <R, F, T1, T2, E> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    if (result1.isFailure() || result2.isFailure()) {
        val errors = listOf(result1, result2).errors()
        return transformErrors(errors)
    }
    return transformValues(result1.value, result2.value)
}

/**
 * Combines [result1], [result2], and [result3] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, E> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    if (result1.isFailure() || result2.isFailure() || result3.isFailure()) {
        val errors = listOf(result1, result2, result3).errors()
        return transformErrors(errors)
    }
    return transformValues(result1.value, result2.value, result3.value)
}

/**
 * Combines [result1]..[result4] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    if (
        result1.isFailure() || result2.isFailure() ||
        result3.isFailure() || result4.isFailure()
    ) {
        val errors = listOf(result1, result2, result3, result4).errors()
        return transformErrors(errors)
    }
    return transformValues(
        result1.value, result2.value,
        result3.value, result4.value,
    )
}

/**
 * Combines [result1]..[result5] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    if (
        result1.isFailure() || result2.isFailure() || result3.isFailure() ||
        result4.isFailure() || result5.isFailure()
    ) {
        val errors = listOf(result1, result2, result3, result4, result5).errors()
        return transformErrors(errors)
    }
    return transformValues(
        result1.value, result2.value, result3.value,
        result4.value, result5.value,
    )
}

/**
 * Combines [result1]..[result6] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    if (
        result1.isFailure() || result2.isFailure() || result3.isFailure() ||
        result4.isFailure() || result5.isFailure() || result6.isFailure()
    ) {
        val errors = listOf(result1, result2, result3, result4, result5, result6).errors()
        return transformErrors(errors)
    }
    return transformValues(
        result1.value, result2.value, result3.value,
        result4.value, result5.value, result6.value,
    )
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in iteration order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T, E> Factory.flatCombine(
    results: Iterable<DataResult<T, E>>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    val errors = mutableListOf<E>()
    val values = mutableListOf<T>()
    for (result in results) {
        when (result) {
            is DataResult.Success -> if (errors.isEmpty()) values.add(result.value)
            is DataResult.Failure -> errors.add(result.error)
        }
    }
    if (errors.isNotEmpty()) {
        return transformErrors(errors)
    }
    return transformValues(values)
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T, E> Factory.flatCombine(
    vararg results: DataResult<T, E>,
    transformErrors: Factory.(List<E>) -> DataResult<R, F>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(transformErrors, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombine(
        results = results.toList(),
        transformErrors = transformErrors,
        transformValues = transformValues,
    )
}
//endregion
