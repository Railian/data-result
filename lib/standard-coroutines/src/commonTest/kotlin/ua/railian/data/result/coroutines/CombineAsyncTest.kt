@file:OptIn(ExperimentalCoroutinesApi::class)

package ua.railian.data.result.coroutines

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
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class CombineAsyncTest {

    @Test
    fun combineAsyncRunsInParallel() = runTest {
        val result = DataResult.combineAsync(
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.success(1)
            },
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.success(2)
            },
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.success(3)
            },
        ) { a, b, c -> a + b + c }

        assertTrue(result.isSuccess())
        assertEquals(6, result.value)
        assertEquals(MEDIUM_DELAY_MS, currentTime)
    }

    @Test
    fun failFastCancelsSiblings() = runTest {
        var siblingCancelled = false
        var transformCalled = false

        val result = DataResult.combineAsync(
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
                DataResult.failure("fast-fail")
            },
        ) { a, b ->
            transformCalled = true
            "$a-$b"
        }

        assertTrue(result.isFailure())
        assertEquals("fast-fail", result.error)
        assertTrue(siblingCancelled)
        assertFalse(transformCalled)
        assertEquals(SHORT_DELAY_MS, currentTime)
    }

    @Test
    fun failFastNullableError() = runTest {
        val result = DataResult.combineAsync<String, String, String, String?>(
            {
                delay(LONG_DELAY_MS)
                DataResult.success("slow")
            },
            {
                delay(SHORT_DELAY_MS)
                DataResult.failure(null)
            },
        ) { a, b -> "$a-$b" }

        assertTrue(result.isFailure())
        assertNull(result.error)
        assertEquals(SHORT_DELAY_MS, currentTime)
    }

    @Test
    fun nestedCancelsCleanly() = runTest {
        var outerSiblingCancelled = false
        val innerFailResult = DataResult.combineAsync(
            {
                DataResult.combineAsync(
                    {
                        delay(LONG_DELAY_MS)
                        DataResult.success("inner-slow")
                    },
                    {
                        delay(SHORT_DELAY_MS)
                        DataResult.failure("inner-fail")
                    },
                ) { a, b -> "$a-$b" }
            },
            {
                try {
                    delay(LONG_DELAY_MS)
                    DataResult.success("outer-slow")
                } catch (e: CancellationException) {
                    outerSiblingCancelled = true
                    throw e
                }
            },
        ) { a, b -> "$a+$b" }

        assertTrue(innerFailResult.isFailure())
        assertEquals("inner-fail", innerFailResult.error)
        assertTrue(outerSiblingCancelled)

        var innerChildCancelled = false
        val outerFailResult = DataResult.combineAsync(
            {
                DataResult.combineAsync(
                    {
                        try {
                            delay(LONG_DELAY_MS)
                            DataResult.success("a")
                        } catch (e: CancellationException) {
                            innerChildCancelled = true
                            throw e
                        }
                    },
                    {
                        delay(LONG_DELAY_MS)
                        DataResult.success("b")
                    },
                ) { a, b -> "$a-$b" }
            },
            {
                delay(SHORT_DELAY_MS)
                DataResult.failure("outer-fail")
            },
        ) { a, b -> "$a+$b" }

        assertTrue(outerFailResult.isFailure())
        assertEquals("outer-fail", outerFailResult.error)
        assertTrue(innerChildCancelled)
    }

    @Test
    fun externalCancelPropagates() = runTest {
        val started = CompletableDeferred<Unit>()
        var childCancelled = false
        var caughtExternalCancel = false

        val job = launch {
            try {
                val ignored = DataResult.combineAsync(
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
                ) { a, b -> "$a-$b" }
                error("Expected cancellation, got $ignored")
            } catch (e: CancellationException) {
                caughtExternalCancel = true
                throw e
            }
        }

        started.await()
        job.cancel(CancellationException("external"))
        job.join()

        assertTrue(childCancelled)
        assertTrue(caughtExternalCancel)
    }

    @Test
    fun rethrowsAndCancelsSibling() = runTest {
        var siblingCancelled = false

        assertFailsWith<IllegalStateException> {
            val ignored = DataResult.combineAsync(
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
                    failingResult("boom")
                },
            ) { a, b -> "$a-$b" }
            error("Unexpected $ignored")
        }

        assertTrue(siblingCancelled)
    }

    @Test
    fun aritiesFourToSix() = runTest {
        val r4 = DataResult.combineAsync(
            { DataResult.success(1) },
            { DataResult.success(2) },
            { DataResult.success(3) },
            { DataResult.success(4) },
        ) { a, b, c, d -> a + b + c + d }
        assertEquals(DataResult.success(10), r4)

        val r5 = DataResult.combineAsync(
            { DataResult.success(1) },
            { DataResult.success(2) },
            { DataResult.success(3) },
            { DataResult.success(4) },
            { DataResult.success(5) },
        ) { a, b, c, d, e -> a + b + c + d + e }
        assertEquals(DataResult.success(15), r5)

        val r6 = DataResult.combineAsync(
            { DataResult.success(1) },
            { DataResult.success(2) },
            { DataResult.success(3) },
            { DataResult.success(4) },
            { DataResult.success(5) },
            { DataResult.success(6) },
        ) { a, b, c, d, e, f -> a + b + c + d + e + f }
        assertEquals(DataResult.success(21), r6)
    }

    @Test
    fun collectionsAndFlatCombine() = runTest {

        val iterableSuccess = DataResult.combineAsync(
            results = listOf(
                {
                    delay(MEDIUM_DELAY_MS)
                    DataResult.success("x")
                },
                {
                    delay(MEDIUM_DELAY_MS)
                    DataResult.success("y")
                },
            ),
        ) { it.joinToString("-") }
        assertEquals(DataResult.success("x-y"), iterableSuccess)

        val emptyIterable = DataResult.combineAsync(
            results = emptyList<suspend () -> DataResult<Int, String>>(),
        ) { it.size }
        assertEquals(DataResult.success(0), emptyIterable)

        var varargSiblingCancelled = false
        val varargFail = DataResult.combineAsync(
            {
                try {
                    delay(LONG_DELAY_MS)
                    DataResult.success("slow")
                } catch (e: CancellationException) {
                    varargSiblingCancelled = true
                    throw e
                }
            },
            {
                delay(SHORT_DELAY_MS)
                DataResult.failure("v-err")
            },
        ) { it.joinToString() }
        assertEquals(DataResult.failure("v-err"), varargFail)
        assertTrue(varargSiblingCancelled)

        val flatFail = DataResult.flatCombineAsync(
            { DataResult.success(1) },
            { DataResult.success(2) },
        ) { a, b -> failure("sum=${a + b}") }
        assertEquals(DataResult.failure("sum=3"), flatFail)
    }

    @Test
    fun transformErrorsInParallel() = runTest {
        var slowFinished = false

        val accumulated = DataResult.combineAsync(
            {
                delay(MEDIUM_DELAY_MS)
                slowFinished = true
                DataResult.failure("e1")
            },
            {
                delay(SHORT_DELAY_MS)
                DataResult.failure("e2")
            },
            {
                delay(MEDIUM_DELAY_MS)
                DataResult.success("ok")
            },
            transformErrors = { it.joinToString(",") },
        ) { a, b, c -> "$a-$b-$c" }

        assertTrue(slowFinished)
        assertEquals(MEDIUM_DELAY_MS, currentTime)
        assertEquals(DataResult.failure("e1,e2"), accumulated)

        val recovered = DataResult.flatCombineAsync(
            results = listOf(
                { DataResult.failure("e1") },
                { DataResult.failure("e2") },
            ),
            transformErrors = { success("recovered:${it.size}") },
        ) { success(it.joinToString()) }
        assertEquals(DataResult.success("recovered:2"), recovered)
    }

    private fun failingResult(message: String): DataResult<String, String> = error(message)

    private companion object {
        const val SHORT_DELAY_MS = 50L
        const val MEDIUM_DELAY_MS = 100L
        const val LONG_DELAY_MS = 10_000L
    }
}
