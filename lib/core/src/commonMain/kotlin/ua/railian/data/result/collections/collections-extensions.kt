package ua.railian.data.result.collections

import ua.railian.data.result.DataResult

//region Filters
/**
 * Filters a collection of [DataResult] objects, returning a list
 * containing only the successful results.
 */
public fun <T> Iterable<DataResult<T, *>>.filterIsSuccess(
): List<DataResult.Success<T, Nothing>> {
    return filterIsInstance<DataResult.Success<T, Nothing>>()
}

/**
 * Filters an array of [DataResult] objects, returning a list
 * containing only the successful results.
 */
public fun <T> Array<out DataResult<T, *>>.filterIsSuccess(
): List<DataResult.Success<T, Nothing>> {
    return filterIsInstance<DataResult.Success<T, Nothing>>()
}

/**
 * Filters a collection of [DataResult] objects, returning a list
 * containing only the failed results.
 */
public fun <E> Iterable<DataResult<*, E>>.filterIsFailure(
): List<DataResult.Failure<Nothing, E>> {
    return filterIsInstance<DataResult.Failure<Nothing, E>>()
}

/**
 * Filters an array of [DataResult] objects, returning a list
 * containing only the failed results.
 */
public fun <E> Array<out DataResult<*, E>>.filterIsFailure(
): List<DataResult.Failure<Nothing, E>> {
    return filterIsInstance<DataResult.Failure<Nothing, E>>()
}
//endregion

//region Extractions
/**
 * Extracts the values from a collection of [DataResult.Success] objects.
 */
public inline val <T> Iterable<DataResult<T, *>>.values: List<T>
    get() = buildList {
        for (result in this@values) {
            if (result is DataResult.Success) add(result.value)
        }
    }

/**
 * Extracts the values from an array of [DataResult.Success] objects.
 */
public inline val <T> Array<out DataResult<T, *>>.values: List<T>
    get() = buildList {
        for (result in this@values) {
            if (result is DataResult.Success) add(result.value)
        }
    }

/**
 * Extracts the errors from a collection of [DataResult.Failure] objects.
 */
public inline val <E> Iterable<DataResult<*, E>>.errors: List<E>
    get() = buildList {
        for (result in this@errors) {
            if (result is DataResult.Failure) add(result.error)
        }
    }

/**
 * Extracts the errors from an array of [DataResult.Failure] objects.
 */
public inline val <E> Array<out DataResult<*, E>>.errors: List<E>
    get() = buildList {
        for (result in this@errors) {
            if (result is DataResult.Failure) add(result.error)
        }
    }
//endregion
