package ua.railian.data.result.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.isSuccess
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class CoroutinesExtensionsTest {

    @Test
    fun awaitReturnsSuccess() = runTest {
        val deferred = CompletableDeferred("value")

        val result = deferred.awaitAsDataResult { failure("err") }

        assertTrue(result.isSuccess())
        assertEquals("value", result.value)
    }

    @Test
    fun awaitHandlesException() = runTest {
        val deferred = CompletableDeferred<String>().apply {
            completeExceptionally(IllegalStateException("boom"))
        }

        val result = deferred.awaitAsDataResult { failure(it.message ?: "unknown") }

        assertTrue(result.isFailure())
        assertEquals("boom", result.error)
    }

    @Test
    fun awaitRethrowsCancel() = runTest {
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

    @Test
    fun flowExtractionsUnwrapResults() = runTest {
        val source = flowOf<DataResult<String?, String?>>(
            DataResult.success("a"),
            DataResult.success(null),
            DataResult.failure("err"),
            DataResult.failure(null),
        )

        assertEquals(listOf("a", null), source.values().toList())
        assertEquals(listOf("err", null), source.errors().toList())
        assertEquals(listOf("a", null, "fallback", "fallback"), source.valuesOrDefault("fallback").toList())
        assertEquals(listOf("a", null, "e:err", "e:null"), source.valuesOrElse(onFailure = { "e:$it" }).toList())
    }
}
