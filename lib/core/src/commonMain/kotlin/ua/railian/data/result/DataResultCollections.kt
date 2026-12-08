package ua.railian.data.result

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
 * Filters a sequence of [DataResult] objects, returning a lazy sequence
 * containing only the successful results.
 */
public fun <T> Sequence<DataResult<T, *>>.filterIsSuccess(
): Sequence<DataResult.Success<T, Nothing>> {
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

/**
 * Filters a sequence of [DataResult] objects, returning a lazy sequence
 * containing only the failed results.
 */
public fun <E> Sequence<DataResult<*, E>>.filterIsFailure(
): Sequence<DataResult.Failure<Nothing, E>> {
    return filterIsInstance<DataResult.Failure<Nothing, E>>()
}
//endregion

//region Extractions
/**
 * Extracts the values from a collection of [DataResult.Success] objects.
 */
public fun <T> Iterable<DataResult<T, *>>.values(): List<T> = buildList {
    for (result in this@values) {
        if (result is DataResult.Success) add(result.value)
    }
}

/**
 * Extracts the values from an array of [DataResult.Success] objects.
 */
public fun <T> Array<out DataResult<T, *>>.values(): List<T> = buildList {
    for (result in this@values) {
        if (result is DataResult.Success) add(result.value)
    }
}

/**
 * Lazily extracts the values from a sequence of [DataResult.Success] objects.
 */
public fun <T> Sequence<DataResult<T, *>>.values(): Sequence<T> =
    filterIsSuccess().map { it.value }

/**
 * Extracts the errors from a collection of [DataResult.Failure] objects.
 */
public fun <E> Iterable<DataResult<*, E>>.errors(): List<E> = buildList {
    for (result in this@errors) {
        if (result is DataResult.Failure) add(result.error)
    }
}

/**
 * Extracts the errors from an array of [DataResult.Failure] objects.
 */
public fun <E> Array<out DataResult<*, E>>.errors(): List<E> = buildList {
    for (result in this@errors) {
        if (result is DataResult.Failure) add(result.error)
    }
}

/**
 * Lazily extracts the errors from a sequence of [DataResult.Failure] objects.
 */
public fun <E> Sequence<DataResult<*, E>>.errors(): Sequence<E> =
    filterIsFailure().map { it.error }
//endregion
