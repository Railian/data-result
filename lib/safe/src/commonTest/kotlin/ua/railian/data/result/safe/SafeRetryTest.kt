package ua.railian.data.result.safe

import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.isSuccess
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class SafeRetryTest {

    @Test
    fun retryZeroRunsOnce() {
        val attempts = mutableListOf<Int>()

        val result = DataResult.runCatching(
            retryAttempts = 0,
            handleFinalException = { failure(it.message ?: "unknown") },
            block = { attempt ->
                attempts.add(attempt)
                error("fail-$attempt")
            },
        )

        assertEquals(listOf(0), attempts)
        assertTrue(result.isFailure())
        assertEquals("fail-0", result.error)
    }

    @Test
    fun retrySucceedsOnLastTry() {
        val attempts = mutableListOf<Int>()

        val result = DataResult.runCatching(
            retryAttempts = 2,
            handleFinalException = { failure(it.message ?: "unknown") },
            block = { attempt ->
                attempts.add(attempt)
                if (attempt < 2) error("fail-$attempt")
                "ok-$attempt"
            },
        )

        assertEquals(listOf(0, 1, 2), attempts)
        assertTrue(result.isSuccess())
        assertEquals("ok-2", result.value)
    }

    @Test
    fun retryRejectsNegative() {
        assertFailsWith<IllegalArgumentException> {
            DataResult.runCatching(
                retryAttempts = -1,
                handleFinalException = { failure("err") },
                block = { "ok" },
            )
        }
    }

    @Test
    fun retryRethrowsCancel() {
        val attempts = mutableListOf<Int>()
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            DataResult.runCatching(
                retryAttempts = 2,
                handleFinalException = {
                    handlerCalled = true
                    failure("handled")
                },
                block = { attempt ->
                    attempts.add(attempt)
                    throw CancellationException("cancelled")
                },
            )
        }

        assertEquals(listOf(0), attempts)
        assertFalse(handlerCalled)
    }
}
