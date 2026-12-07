@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result.safe

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.cancellation.CancellationException

@PublishedApi
@Suppress("TooGenericExceptionCaught")
internal inline fun <R> runCatchingNonCancellable(
    block: () -> R,
): Result<R> {
    contract { callsInPlace(block, InvocationKind.AT_MOST_ONCE) }
    return try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
}

internal inline fun <R> runCatching(
    retryAttempts: Int,
    block: (attempt: Int) -> R,
): Result<R> {
    var attempt = 0
    while (attempt < retryAttempts - 1) {
        val result = runCatchingNonCancellable { block(attempt++) }
        if (result.isSuccess) return result
    }
    return runCatchingNonCancellable { block(attempt) }
}
