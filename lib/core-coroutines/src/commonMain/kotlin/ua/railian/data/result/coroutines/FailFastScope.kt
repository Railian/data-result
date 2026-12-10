package ua.railian.data.result.coroutines

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.InternalDataResultApi
import ua.railian.data.result.failure
import ua.railian.data.result.getOrElse

/**
 * [CoroutineScope] for fail-fast concurrent execution of [DataResult] tasks
 * inside [failFastScope].
 *
 * - Calling [getOrFail] on a [DataResult.Failure] records the first error
 *   and immediately cancels all sibling coroutines.
 */
@InternalDataResultApi
public class FailFastScope<F> internal constructor(
    private val scope: CoroutineScope,
    private val firstError: CompletableDeferred<F>,
) : CoroutineScope by scope {

    /**
     * Returns the value if this is a [DataResult.Success], or cancels all sibling
     * coroutines and aborts [failFastScope] with this [DataResult.Failure] error.
     */
    public fun <T, E : F> DataResult<T, E>.getOrFail(): T {
        return getOrElse {
            firstError.complete(it)
            throw FailFastException()
        }
    }
}

/**
 * Runs [block] inside a structured [coroutineScope] with a [FailFastScope].
 *
 * - **Fail-fast:** the first [FailFastScope.getOrFail] call on a [DataResult.Failure]
 *   cancels all sibling coroutines and returns that error.
 */
@InternalDataResultApi
@Suppress("SwallowedException")
public suspend fun <R, F> failFastScope(
    block: suspend FailFastScope<F>.() -> DataResult<R, F>,
): DataResult<R, F> {
    val firstError = CompletableDeferred<F>()
    return try {
        coroutineScope { FailFastScope(this, firstError).block() }
    } catch (_: FailFastException) {
        Factory.failure(firstError.await())
    }
}

private class FailFastException : Exception()
