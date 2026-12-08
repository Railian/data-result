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
 * A [CoroutineScope] for fail-fast concurrent execution of [DataResult]-producing tasks.
 * Calling [getOrFail] on a [DataResult.Failure] records the first error and immediately
 * cancels all sibling coroutines inside [failFastScope].
 */
@InternalDataResultApi
public class FailFastScope<F> internal constructor(
    private val scope: CoroutineScope,
    private val firstError: CompletableDeferred<F>,
) : CoroutineScope by scope {

    public fun <T, E : F> DataResult<T, E>.getOrFail(): T {
        return getOrElse {
            firstError.complete(it)
            throw FailFastException()
        }
    }
}

/**
 * Runs [block] inside a structured [coroutineScope] with a [FailFastScope].
 * As soon as any child calls [FailFastScope.getOrFail] on a [DataResult.Failure],
 * all sibling coroutines are immediately cancelled and that first error is returned as
 * [DataResult.Failure].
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
