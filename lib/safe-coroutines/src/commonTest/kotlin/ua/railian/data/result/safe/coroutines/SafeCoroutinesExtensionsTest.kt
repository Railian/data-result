package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.safe.combine.flow.combineFlowsCatching
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class SafeCoroutinesExtensionsTest {

    @Test
    fun mapResultCatchingCancel() = runTest {
        val source = flowOf<DataResult<String, String>>(DataResult.success("ok"))

        val failed = source.mapResultCatching(
            handleException = { failure(it.message ?: "unknown") },
            transform = { error("boom") },
        ).first()
        assertTrue(failed.isFailure())
        assertEquals("boom", failed.error)

        var handlerCalled = false
        assertFailsWith<CancellationException> {
            source.mapResultCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            ).first()
        }
        assertFalse(handlerCalled)
    }

    @Test
    fun combineFlowsCatchingCancel() = runTest {
        val flow1 = flowOf<DataResult<String, String>>(DataResult.success("a"))
        val flow2 = flowOf<DataResult<String, String>>(DataResult.success("b"))
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            DataResult.combineFlowsCatching(
                flow1 = flow1,
                flow2 = flow2,
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transformValues = { _, _ -> throw CancellationException("cancelled") },
            ).first()
        }

        assertFalse(handlerCalled)
    }

    @Test
    fun mapResultErrorCatchingTest() = runTest {
        val source = flowOf<DataResult<String, String>>(DataResult.failure("err"))

        val mapped = source.mapResultErrorCatching(
            handleException = { failure("exc") },
            transform = { "mapped-$it" },
        ).first()
        assertTrue(mapped.isFailure())
        assertEquals("mapped-err", mapped.error)

        val failed = source.mapResultErrorCatching(
            handleException = { failure(it.message ?: "unknown") },
            transform = { error("boom") },
        ).first()
        assertTrue(failed.isFailure())
        assertEquals("boom", failed.error)

        var handlerCalled = false
        assertFailsWith<CancellationException> {
            source.mapResultErrorCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            ).first()
        }
        assertFalse(handlerCalled)
    }
}
