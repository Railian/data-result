package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.isSuccess
import ua.railian.data.result.safe.runCatching
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class SafeCoroutinesRetryTest {

    @Test
    fun retrySupportsSuspend() = runBlocking {
        var calls = 0

        val result = DataResult.runCatching(
            retryAttempts = 1,
            handleFinalException = { failure(it.message ?: "unknown") },
            block = { attempt ->
                yield()
                calls++
                if (attempt == 0) error("first-failed")
                "succeeded-on-$attempt"
            },
        )

        assertEquals(2, calls)
        assertTrue(result.isSuccess())
        assertEquals("succeeded-on-1", result.value)
    }
}
