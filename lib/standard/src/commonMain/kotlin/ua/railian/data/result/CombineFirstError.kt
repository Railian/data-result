@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result

import ua.railian.data.result.DataResult.Factory
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region combine
/**
 * Combines [result1] and [result2] with [transformValues] when both succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * Useful when assembling a composite model from independent results and a
 * single error is enough to fail the operation. To collect all errors instead
 * of keeping only the first, use the overload accepting `transformErrors`.
 *
 * ```kotlin
 * val dashboard: DataResult<Dashboard, AppError> = DataResult.combine(
 *     result1 = userResult,
 *     result2 = settingsResult,
 * ) { user, settings -> Dashboard(user, settings) }
 * ```
 *
 * @see flatCombine when [transformValues] itself returns a [DataResult].
 */
public inline fun <R, T1, T2, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    transformValues: (T1, T2) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        result1 = result1,
        result2 = result2,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1], [result2], and [result3] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, T1, T2, T3, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    transformValues: (T1, T2, T3) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result4] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, T1, T2, T3, T4, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    transformValues: (T1, T2, T3, T4) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result5] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, T1, T2, T3, T4, T5, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    transformValues: (T1, T2, T3, T4, T5) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result6] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, T1, T2, T3, T4, T5, T6, E> Factory.combine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    transformValues: (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        result6 = result6,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in iteration order.
 *
 * For an empty iterable, [transformValues] is called with an empty list.
 *
 * ```kotlin
 * val total: DataResult<Money, PriceError> =
 *     DataResult.combine(itemPrices) { prices ->
 *         prices.fold(Money.ZERO, Money::plus)
 *     }
 * ```
 *
 * @see flatCombine
 */
public inline fun <R, T, E> Factory.combine(
    results: Iterable<DataResult<T, E>>,
    transformValues: (List<T>) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        results = results,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, T, E> Factory.combine(
    vararg results: DataResult<T, E>,
    transformValues: (List<T>) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return combine(
        results = results,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}
//endregion

//region flatCombine
/**
 * Combines [result1] and [result2] into a [DataResult] with [transformValues] when both succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * Useful when combining values requires an additional check or operation that
 * can itself fail. [transformValues] runs with [Factory] in scope.
 *
 * ```kotlin
 * val order: DataResult<Order, CheckoutError> = DataResult.flatCombine(
 *     result1 = cartResult,
 *     result2 = balanceResult,
 * ) { cart, balance ->
 *     if (balance >= cart.total) success(Order(cart))
 *     else failure(CheckoutError.InsufficientFunds)
 * }
 * ```
 *
 * @see combine when [transformValues] always returns a plain value.
 */
public inline fun <R, F, T1, T2, E : F> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    transformValues: Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1], [result2], and [result3] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, F, T1, T2, T3, E : F> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    transformValues: Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result4] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, F, T1, T2, T3, T4, E : F> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    transformValues: Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result5] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E : F> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    transformValues: Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result6] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E : F> Factory.flatCombine(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    transformValues: Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        result6 = result6,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in iteration order.
 */
public inline fun <R, F, T, E : F> Factory.flatCombine(
    results: Iterable<DataResult<T, E>>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        results = results,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 */
public inline fun <R, F, T, E : F> Factory.flatCombine(
    vararg results: DataResult<T, E>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE) }
    return flatCombine(
        results = results,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}
//endregion
