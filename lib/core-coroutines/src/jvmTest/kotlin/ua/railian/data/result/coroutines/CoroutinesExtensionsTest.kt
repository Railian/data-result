package ua.railian.data.result.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.isSuccess
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class CoroutinesExtensionsTest {

    @Test
    fun awaitReturnsSuccess() = runBlocking {
        val deferred = CompletableDeferred("value")

        val result = deferred.awaitAsDataResult { failure("err") }

        assertTrue(result.isSuccess())
        assertEquals("value", result.value)
    }

    @Test
    fun awaitHandlesException() = runBlocking {
        val deferred = CompletableDeferred<String>().apply {
            completeExceptionally(IllegalStateException("boom"))
        }

        val result = deferred.awaitAsDataResult { failure(it.message ?: "unknown") }

        assertTrue(result.isFailure())
        assertEquals("boom", result.error)
    }

    @Test
    fun awaitRethrowsCancel() = runBlocking {
        val deferred = CompletableDeferred<String>().apply {
            cancel(CancellationException("cancelled"))
        }
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            deferred.awaitAsDataResult {
                handlerCalled = true
                failure("should-not-happen")
            }
        }

        assertFalse(handlerCalled)
    }
}
