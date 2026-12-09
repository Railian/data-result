@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result.safe

import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.failure
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region combineCatching
/**
 * Combines [result1] and [result2] with [transformValues] when both succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * Useful when combining two successful results calls code that may throw
 * (such as decryption, parsing, or serialization). To aggregate all errors
 * instead of returning only the first, use the overload accepting `transformErrors`.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * ```kotlin
 * val payload: DataResult<String, CryptoError> =
 *     DataResult.combineCatching(
 *         result1 = secretKeyResult,
 *         result2 = ciphertextResult,
 *         transformValues = { key, cipher -> decrypt(key, cipher) },
 *         handleException = { failure(CryptoError.DecryptionFailed(it)) },
 *     )
 * ```
 *
 * @see flatCombineCatching when [transformValues] itself returns a [DataResult].
 */
public inline fun <R, F, T1, T2, E : F> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (T1, T2) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return combineCatching(
        result1 = result1,
        result2 = result2,
        handleException = handleException,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1], [result2], and [result3] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, E : F> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (T1, T2, T3) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return combineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        handleException = handleException,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result4] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, E : F> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (T1, T2, T3, T4) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return combineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        handleException = handleException,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result5] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E : F> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (T1, T2, T3, T4, T5) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return combineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        handleException = handleException,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result6] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E : F> Factory.combineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (T1, T2, T3, T4, T5, T6) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return combineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        result6 = result6,
        handleException = handleException,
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
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see flatCombineCatching
 */
public inline fun <R, F, T, E : F> Factory.combineCatching(
    results: Iterable<DataResult<T, E>>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (List<T>) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return DataResult.combineCatching(
        results = results,
        handleException = handleException,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E : F> Factory.combineCatching(
    vararg results: DataResult<T, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: (List<T>) -> R,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return combineCatching(
        results = results,
        handleException = handleException,
        transformErrors = List<E>::first,
        transformValues = transformValues,
    )
}
//endregion

//region flatCombineCatching
/**
 * Combines [result1] and [result2] into a [DataResult] with [transformValues] when both succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * Useful when the combination step can both return a typed [DataResult.Failure]
 * and throw an exception. [transformValues] runs with [Factory] in scope.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see combineCatching when [transformValues] always returns a plain value.
 */
public inline fun <R, F, T1, T2, E : F> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        handleException = handleException,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1], [result2], and [result3] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, E : F> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        handleException = handleException,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result4] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, E : F> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        handleException = handleException,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result5] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E : F> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        result1 = result1,
        result2 = result2,
        result3 = result3,
        result4 = result4,
        result5 = result5,
        handleException = handleException,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines [result1]..[result6] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E : F> Factory.flatCombineCatching(
    result1: DataResult<T1, E>,
    result2: DataResult<T2, E>,
    result3: DataResult<T3, E>,
    result4: DataResult<T4, E>,
    result5: DataResult<T5, E>,
    result6: DataResult<T6, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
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
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in iteration order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E : F> Factory.flatCombineCatching(
    results: Iterable<DataResult<T, E>>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        results = results,
        handleException = handleException,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}

/**
 * Combines all [results] into a [DataResult] with [transformValues] when all succeed;
 * otherwise returns the first [DataResult.Failure] in argument order.
 *
 * - Delegates exceptions thrown by [transformValues] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E : F> Factory.flatCombineCatching(
    vararg results: DataResult<T, E>,
    handleException: Factory.(Throwable) -> DataResult<R, F>,
    transformValues: Factory.(List<T>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract {
        callsInPlace(handleException, InvocationKind.AT_MOST_ONCE)
        callsInPlace(transformValues, InvocationKind.AT_MOST_ONCE)
    }
    return flatCombineCatching(
        results = results,
        handleException = handleException,
        transformErrors = { failure(it.first()) },
        transformValues = transformValues,
    )
}
//endregion
