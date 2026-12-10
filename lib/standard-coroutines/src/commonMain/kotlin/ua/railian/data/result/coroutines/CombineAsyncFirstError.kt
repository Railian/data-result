@file:OptIn(InternalDataResultApi::class)

package ua.railian.data.result.coroutines

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.InternalDataResultApi
import ua.railian.data.result.success

//region combineAsync
/**
 * Runs [result1] and [result2] concurrently and combines their values with [transformValues].
 *
 * Useful for loading independent screen data in parallel when any failure makes
 * the remaining work unnecessary. To wait for all branches and collect every
 * error instead, use the overload accepting `transformErrors`.
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels the sibling coroutine immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 *
 * ```kotlin
 * val dashboard: DataResult<Dashboard, ApiError> =
 *     DataResult.combineAsync(
 *         result1 = { profileApi.fetch(userId) },
 *         result2 = { feedApi.fetchLatest(userId) },
 *     ) { profile, feed -> Dashboard(profile, feed) }
 * ```
 *
 * @see flatCombineAsync when [transformValues] itself returns a [DataResult].
 */
public suspend fun <R, T1, T2, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    transformValues: suspend (T1, T2) -> R,
): DataResult<R, E> = flatCombineAsync(
    result1 = result1,
    result2 = result2,
    transformValues = { v1, v2 -> success(transformValues(v1, v2)) },
)

/**
 * Runs [result1], [result2], and [result3] concurrently and combines their values with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, T1, T2, T3, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    transformValues: suspend (T1, T2, T3) -> R,
): DataResult<R, E> = flatCombineAsync(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    transformValues = { v1, v2, v3 -> success(transformValues(v1, v2, v3)) },
)

/**
 * Runs [result1]..[result4] concurrently and combines their values with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, T1, T2, T3, T4, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    transformValues: suspend (T1, T2, T3, T4) -> R,
): DataResult<R, E> = flatCombineAsync(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    transformValues = { v1, v2, v3, v4 -> success(transformValues(v1, v2, v3, v4)) },
)

/**
 * Runs [result1]..[result5] concurrently and combines their values with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, T1, T2, T3, T4, T5, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    transformValues: suspend (T1, T2, T3, T4, T5) -> R,
): DataResult<R, E> = flatCombineAsync(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    result5 = result5,
    transformValues = { v1, v2, v3, v4, v5 -> success(transformValues(v1, v2, v3, v4, v5)) },
)

/**
 * Runs [result1]..[result6] concurrently and combines their values with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, T1, T2, T3, T4, T5, T6, E> Factory.combineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    transformValues: suspend (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, E> = flatCombineAsync(
    result1 = result1,
    result2 = result2,
    result3 = result3,
    result4 = result4,
    result5 = result5,
    result6 = result6,
    transformValues = { v1, v2, v3, v4, v5, v6 ->
        success(transformValues(v1, v2, v3, v4, v5, v6))
    },
)

/**
 * Runs all [results] concurrently and combines their values in input order with [transformValues].
 *
 * For an empty iterable, [transformValues] is called with an empty list.
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 *
 * ```kotlin
 * val profiles = DataResult.combineAsync(
 *     results = userIds.map { id -> suspend { profileApi.fetch(id) } },
 * ) { loaded -> loaded }
 * ```
 *
 * @see flatCombineAsync
 */
public suspend fun <R, T, E> Factory.combineAsync(
    results: Iterable<suspend () -> DataResult<T, E>>,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, E> = flatCombineAsync(
    results = results,
    transformValues = { values -> success(transformValues(values)) },
)

/**
 * Runs all [results] concurrently and combines their values in input order with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, T, E> Factory.combineAsync(
    vararg results: suspend () -> DataResult<T, E>,
    transformValues: suspend (List<T>) -> R,
): DataResult<R, E> = flatCombineAsync(
    results = results.asList(),
    transformValues = { values -> success(transformValues(values)) },
)
//endregion

//region flatCombineAsync
/**
 * Runs [result1] and [result2] concurrently and combines their values into a [DataResult] with [transformValues].
 *
 * Useful when the combination step itself can fail (such as validating or
 * persisting the combined data). [transformValues] runs with [Factory] in scope.
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels the sibling coroutine immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 *
 * ```kotlin
 * val order: DataResult<Order, CheckoutError> =
 *     DataResult.flatCombineAsync(
 *         result1 = { cartRepo.load(cartId) },
 *         result2 = { walletApi.fetchBalance(userId) },
 *     ) { cart, balance ->
 *         if (balance >= cart.total) success(Order(cart))
 *         else failure(CheckoutError.InsufficientFunds)
 *     }
 * ```
 *
 * @see combineAsync when [transformValues] always returns a plain value.
 */
public suspend fun <R, F, T1, T2, E : F> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    transformValues: suspend Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> = failFastScope {
    val deferred1 = async { result1().getOrFail() }
    val deferred2 = async { result2().getOrFail() }
    Factory.transformValues(deferred1.await(), deferred2.await())
}

/**
 * Runs [result1], [result2], and [result3] concurrently and combines their values into a [DataResult]
 * with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, E : F> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    transformValues: suspend Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> = failFastScope {
    val deferred1 = async { result1().getOrFail() }
    val deferred2 = async { result2().getOrFail() }
    val deferred3 = async { result3().getOrFail() }
    Factory.transformValues(deferred1.await(), deferred2.await(), deferred3.await())
}

/**
 * Runs [result1]..[result4] concurrently and combines their values into a [DataResult] with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, E : F> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    transformValues: suspend Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> = failFastScope {
    val deferred1 = async { result1().getOrFail() }
    val deferred2 = async { result2().getOrFail() }
    val deferred3 = async { result3().getOrFail() }
    val deferred4 = async { result4().getOrFail() }
    Factory.transformValues(
        deferred1.await(), deferred2.await(),
        deferred3.await(), deferred4.await(),
    )
}

/**
 * Runs [result1]..[result5] concurrently and combines their values into a [DataResult] with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, E : F> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> = failFastScope {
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

/**
 * Runs [result1]..[result6] concurrently and combines their values into a [DataResult] with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T1, T2, T3, T4, T5, T6, E : F> Factory.flatCombineAsync(
    result1: suspend () -> DataResult<T1, E>,
    result2: suspend () -> DataResult<T2, E>,
    result3: suspend () -> DataResult<T3, E>,
    result4: suspend () -> DataResult<T4, E>,
    result5: suspend () -> DataResult<T5, E>,
    result6: suspend () -> DataResult<T6, E>,
    transformValues: suspend Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> = failFastScope {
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

/**
 * Runs all [results] concurrently and combines their values in input order into a [DataResult] with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T, E : F> Factory.flatCombineAsync(
    results: Iterable<suspend () -> DataResult<T, E>>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = failFastScope {
    val deferreds = results.map { result -> async { result().getOrFail() } }
    Factory.transformValues(deferreds.awaitAll())
}

/**
 * Runs all [results] concurrently and combines their values in input order into a [DataResult] with [transformValues].
 *
 * - **Fail-fast:** the first [DataResult.Failure] cancels sibling coroutines immediately and is returned.
 * - **Exceptions:** any thrown exception cancels siblings and is rethrown.
 */
public suspend fun <R, F, T, E : F> Factory.flatCombineAsync(
    vararg results: suspend () -> DataResult<T, E>,
    transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> = flatCombineAsync(
    results = results.asList(),
    transformValues = transformValues,
)
//endregion
