package ua.railian.data.result

//region Filters
/**
 * Returns a list containing only the [Success][DataResult.Success] elements,
 * preserving iteration order.
 *
 * Use [values] if you want the unwrapped values directly
 * instead of [DataResult.Success] wrappers.
 *
 * ```kotlin
 * val results = listOf(
 *     DataResult.success("Alice"),
 *     DataResult.failure(Error.NotFound),
 * )
 * val successes = results.filterIsSuccess() // [Success("Alice")]
 * ```
 *
 * @see values
 * @see filterIsFailure
 */
public fun <T> Iterable<DataResult<T, *>>.filterIsSuccess(
): List<DataResult.Success<T, Nothing>> {
    return filterIsInstance<DataResult.Success<T, Nothing>>()
}

/**
 * Returns a list containing only the [Success][DataResult.Success] elements,
 * preserving array order.
 *
 * @see values
 * @see filterIsFailure
 */
public fun <T> Array<out DataResult<T, *>>.filterIsSuccess(
): List<DataResult.Success<T, Nothing>> {
    return filterIsInstance<DataResult.Success<T, Nothing>>()
}

/**
 * Returns a lazy sequence containing only the [Success][DataResult.Success] elements,
 * preserving encounter order.
 *
 * Evaluates lazily without allocating intermediate collections.
 *
 * @see values
 * @see filterIsFailure
 */
public fun <T> Sequence<DataResult<T, *>>.filterIsSuccess(
): Sequence<DataResult.Success<T, Nothing>> {
    return filterIsInstance<DataResult.Success<T, Nothing>>()
}

/**
 * Returns a list containing only the [Failure][DataResult.Failure] elements,
 * preserving iteration order.
 *
 * Use [errors] if you want the unwrapped errors directly
 * instead of [DataResult.Failure] wrappers.
 *
 * @see errors
 * @see filterIsSuccess
 */
public fun <E> Iterable<DataResult<*, E>>.filterIsFailure(
): List<DataResult.Failure<Nothing, E>> {
    return filterIsInstance<DataResult.Failure<Nothing, E>>()
}

/**
 * Returns a list containing only the [Failure][DataResult.Failure] elements,
 * preserving array order.
 *
 * @see errors
 * @see filterIsSuccess
 */
public fun <E> Array<out DataResult<*, E>>.filterIsFailure(
): List<DataResult.Failure<Nothing, E>> {
    return filterIsInstance<DataResult.Failure<Nothing, E>>()
}

/**
 * Returns a lazy sequence containing only the [Failure][DataResult.Failure] elements,
 * preserving encounter order.
 *
 * Evaluates lazily without allocating intermediate collections.
 *
 * @see errors
 * @see filterIsSuccess
 */
public fun <E> Sequence<DataResult<*, E>>.filterIsFailure(
): Sequence<DataResult.Failure<Nothing, E>> {
    return filterIsInstance<DataResult.Failure<Nothing, E>>()
}
//endregion

//region Extractions
/**
 * Returns the values of all [Success][DataResult.Success] elements in iteration order,
 * ignoring failures.
 *
 * - Preserves `null` values when [T] is nullable (unlike `mapNotNull { it.getOrNull() }`).
 *
 * ```kotlin
 * val results = listOf(
 *     DataResult.success("Alice"),
 *     DataResult.failure(Error.NotFound),
 * )
 * val names = results.values() // ["Alice"]
 * ```
 *
 * @see errors
 * @see filterIsSuccess
 */
public fun <T> Iterable<DataResult<T, *>>.values(): List<T> = buildList {
    for (result in this@values) {
        if (result is DataResult.Success) add(result.value)
    }
}

/**
 * Returns the values of all [Success][DataResult.Success] elements in array order,
 * ignoring failures.
 *
 * - Preserves `null` values when [T] is nullable.
 *
 * @see errors
 * @see filterIsSuccess
 */
public fun <T> Array<out DataResult<T, *>>.values(): List<T> = buildList {
    for (result in this@values) {
        if (result is DataResult.Success) add(result.value)
    }
}

/**
 * Returns a lazy sequence of values from all [Success][DataResult.Success] elements
 * in encounter order, ignoring failures.
 *
 * - Evaluates lazily without allocating intermediate collections.
 * - Preserves `null` values when [T] is nullable.
 *
 * @see errors
 * @see filterIsSuccess
 */
public fun <T> Sequence<DataResult<T, *>>.values(): Sequence<T> =
    filterIsSuccess().map { it.value }

/**
 * Returns the errors of all [Failure][DataResult.Failure] elements in iteration order,
 * ignoring successes.
 *
 * - Preserves `null` errors when [E] is nullable (unlike `mapNotNull { it.errorOrNull() }`).
 *
 * ```kotlin
 * val results = listOf(
 *     DataResult.success("Alice"),
 *     DataResult.failure(Error.NotFound),
 * )
 * val failures = results.errors() // [Error.NotFound]
 * ```
 *
 * @see values
 * @see filterIsFailure
 */
public fun <E> Iterable<DataResult<*, E>>.errors(): List<E> = buildList {
    for (result in this@errors) {
        if (result is DataResult.Failure) add(result.error)
    }
}

/**
 * Returns the errors of all [Failure][DataResult.Failure] elements in array order,
 * ignoring successes.
 *
 * - Preserves `null` errors when [E] is nullable.
 *
 * @see values
 * @see filterIsFailure
 */
public fun <E> Array<out DataResult<*, E>>.errors(): List<E> = buildList {
    for (result in this@errors) {
        if (result is DataResult.Failure) add(result.error)
    }
}

/**
 * Returns a lazy sequence of errors from all [Failure][DataResult.Failure] elements
 * in encounter order, ignoring successes.
 *
 * - Evaluates lazily without allocating intermediate collections.
 * - Preserves `null` errors when [E] is nullable.
 *
 * @see values
 * @see filterIsFailure
 */
public fun <E> Sequence<DataResult<*, E>>.errors(): Sequence<E> =
    filterIsFailure().map { it.error }
//endregion
