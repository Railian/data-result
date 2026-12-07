package ua.railian.data.result

import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class ToDataResultTest {

    @Test
    fun toDataResultMapsSuccess() {
        val result = Result.success("ok").toDataResult { failure("err") }

        assertTrue(result.isSuccess())
        assertEquals("ok", result.value)
    }

    @Test
    fun toDataResultMapsException() {
        val result = Result.failure<String>(IllegalStateException("boom"))
            .toDataResult { failure(it.message ?: "unknown") }

        assertTrue(result.isFailure())
        assertEquals("boom", result.error)
    }

    @Test
    fun toDataResultRethrowsCancel() {
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            Result.failure<String>(CancellationException("cancelled"))
                .toDataResult {
                    handlerCalled = true
                    failure("should-not-happen")
                }
        }

        assertFalse(handlerCalled)
    }
}
