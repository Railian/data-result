@file:OptIn(ExperimentalCoroutinesApi::class)

package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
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

internal class SafeCombineAsyncTest {

    @Test
    fun parallelAndCancelsOnFail() = runTest {
        var siblingCancelled = false
        var handlerCalled = false

        val ok = DataResult.combineAsyncCatching(
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.success(10)
            },
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.success(20)
            },
            handleException = { failure("unexpected") },
        ) { a, b -> a + b }
        assertEquals(DataResult.success(30), ok)
        assertEquals(MEDIUM_DELAY_MS, currentTime)

        val failed = DataResult.combineAsyncCatching(
            {
                try {
                    delay(LONG_DELAY_MS)
                    DataResult.success("slow")
                } catch (e: CancellationException) {
                    siblingCancelled = true
                    throw e
                }
            },
            {
                delay(SHORT_DELAY_MS)
                DataResult.failure("domain-err")
            },
            handleException = {
                handlerCalled = true
                failure("exc")
            },
        ) { a, b -> "$a-$b" }

        assertEquals(DataResult.failure("domain-err"), failed)
        assertTrue(siblingCancelled)
        assertFalse(handlerCalled)
        assertEquals(MEDIUM_DELAY_MS + SHORT_DELAY_MS, currentTime)
    }

    @Test
    fun handlesBlockException() = runTest {
        var siblingCancelled = false
        var handlerCount = 0

        val result = DataResult.combineAsyncCatching(
            {
                try {
                    delay(LONG_DELAY_MS)
                    DataResult.success("slow")
                } catch (e: CancellationException) {
                    siblingCancelled = true
                    throw e
                }
            },
            {
                delay(SHORT_DELAY_MS)
                throwingResult("block-boom")
            },
            handleException = {
                handlerCount++
                failure("caught:${it.message}")
            },
        ) { a, b -> "$a-$b" }

        assertTrue(result.isFailure())
        assertEquals("caught:block-boom", result.error)
        assertTrue(siblingCancelled)
        assertEquals(1, handlerCount)
        assertEquals(SHORT_DELAY_MS, currentTime)
    }

    @Test
    fun recoveryAndTransformError() = runTest {
        val recoveredFromBlock = DataResult.combineAsyncCatching(
            { throwingResult("boom") },
            { DataResult.success("b") },
            handleException = { success("fallback:${it.message}") },
        ) { a, b -> "$a-$b" }
        assertTrue(recoveredFromBlock.isSuccess())
        assertEquals("fallback:boom", recoveredFromBlock.value)

        val caughtFromTransform = DataResult.combineAsyncCatching(
            { DataResult.success("a") },
            { DataResult.success("b") },
            handleException = { failure("transform:${it.message}") },
        ) { _, _ -> error("transform-boom") }
        assertEquals(DataResult.failure("transform:transform-boom"), caughtFromTransform)
    }

    @Test
    fun rethrowsCancelAndHandler() = runTest {
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            val ignored = DataResult.combineAsyncCatching(
                { DataResult.success("a") },
                { cancellingResult("cancelled-block") },
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
            ) { a, b -> "$a-$b" }
            error("Unexpected $ignored")
        }
        assertFalse(handlerCalled)

        var handlerInvocations = 0
        assertFailsWith<IllegalArgumentException> {
            val ignored = DataResult.combineAsyncCatching(
                { throwingResult("source-boom") },
                { DataResult.success("b") },
                handleException = {
                    handlerInvocations++
                    throw IllegalArgumentException("handler-boom")
                },
            ) { a, b -> "$a-$b" }
            error("Unexpected $ignored")
        }
        assertEquals(1, handlerInvocations)

        val started = CompletableDeferred<Unit>()
        var childCancelled = false
        val job = launch {
            val ignored = DataResult.combineAsyncCatching(
                {
                    started.complete(Unit)
                    try {
                        delay(LONG_DELAY_MS)
                        DataResult.success("a")
                    } catch (e: CancellationException) {
                        childCancelled = true
                        throw e
                    }
                },
                {
                    delay(LONG_DELAY_MS)
                    DataResult.success("b")
                },
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
            ) { a, b -> "$a-$b" }
            error("Unexpected $ignored")
        }
        started.await()
        job.cancel(CancellationException("external"))
        job.join()
        assertTrue(childCancelled)
        assertFalse(handlerCalled)
    }

    @Test
    fun transformErrorsCatching() = runTest {
        val accumulated = DataResult.combineAsyncCatching(
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.failure("e1")
            },
            {
                delay(SHORT_DELAY_MS)
                DataResult.failure("e2")
            },
            handleException = { failure("exc") },
            transformErrors = { it.joinToString("+") },
        ) { a, b -> "$a-$b" }
        assertEquals(DataResult.failure("e1+e2"), accumulated)
        assertEquals(MEDIUM_DELAY_MS, currentTime)

        var siblingCancelled = false
        val blockThrown = DataResult.combineAsyncCatching(
            {
                try {
                    delay(LONG_DELAY_MS)
                    DataResult.failure("e1")
                } catch (e: CancellationException) {
                    siblingCancelled = true
                    throw e
                }
            },
            {
                delay(SHORT_DELAY_MS)
                throwingResult("explode")
            },
            handleException = { failure("caught:${it.message}") },
            transformErrors = { it.joinToString() },
        ) { a, b -> "$a-$b" }
        assertEquals(DataResult.failure("caught:explode"), blockThrown)
        assertTrue(siblingCancelled)

        var handlerCalls = 0
        assertFailsWith<IllegalArgumentException> {
            val ignored = DataResult.combineAsyncCatching(
                { DataResult.failure("e1") },
                { DataResult.failure("e2") },
                handleException = {
                    handlerCalls++
                    throw IllegalArgumentException("handler-fail")
                },
                transformErrors = { error("transform-errors-boom") },
            ) { a, b -> "$a-$b" }
            error("Unexpected $ignored")
        }
        assertEquals(1, handlerCalls)
    }

    @Test
    fun aritiesAndCollections() = runTest {
        val r6 = DataResult.combineAsyncCatching(
            { DataResult.success(1) },
            { DataResult.success(2) },
            { DataResult.success(3) },
            { DataResult.success(4) },
            { DataResult.success(5) },
            { DataResult.success(6) },
            handleException = { failure("exc") },
        ) { a, b, c, d, e, f -> a + b + c + d + e + f }
        assertEquals(DataResult.success(21), r6)

        val iterable = DataResult.flatCombineAsyncCatching(
            results = listOf(
                { DataResult.success("a") },
                { DataResult.success("b") },
            ),
            handleException = { failure("exc") },
        ) { values -> success(values.joinToString(":")) }
        assertEquals(DataResult.success("a:b"), iterable)

        val vararg = DataResult.combineAsyncCatching(
            { DataResult.failure("e1") },
            { DataResult.failure("e2") },
            handleException = { failure("exc") },
            transformErrors = { it.joinToString(",") },
        ) { it.joinToString() }
        assertEquals(DataResult.failure("e1,e2"), vararg)
    }

    private fun throwingResult(message: String): DataResult<String, String> = error(message)

    private fun cancellingResult(message: String): DataResult<String, String> =
        throw CancellationException(message)

    private companion object {
        const val SHORT_DELAY_MS = 50L
        const val MEDIUM_DELAY_MS = 100L
        const val LONG_DELAY_MS = 10_000L
    }
}
