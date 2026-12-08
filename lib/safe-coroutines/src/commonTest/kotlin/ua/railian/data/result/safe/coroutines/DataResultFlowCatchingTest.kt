package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import ua.railian.data.result.DataResult
import ua.railian.data.result.coroutines.emitAll
import ua.railian.data.result.coroutines.emitAllFailure
import ua.railian.data.result.coroutines.emitAllSuccess
import ua.railian.data.result.coroutines.emitFailure
import ua.railian.data.result.coroutines.emitSuccess
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class DataResultFlowCatchingTest {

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
    fun mapErrorResultCatchingTest() = runTest {
        val source = flowOf<DataResult<String, String>>(DataResult.failure("err"))

        val mapped = source.mapErrorResultCatching(
            handleException = { failure("exc") },
            transform = { "mapped-$it" },
        ).first()
        assertTrue(mapped.isFailure())
        assertEquals("mapped-err", mapped.error)

        val failed = source.mapErrorResultCatching(
            handleException = { failure(it.message ?: "unknown") },
            transform = { error("boom") },
        ).first()
        assertTrue(failed.isFailure())
        assertEquals("boom", failed.error)

        var handlerCalled = false
        assertFailsWith<CancellationException> {
            source.mapErrorResultCatching(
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
    fun buildFlowCatchingEmitsAll() = runTest {
        val resultFlow = DataResult.buildFlowCatching<String, String>(
            handleException = { failure("unexpected") },
        ) {
            emitSuccess("one")
            emitFailure("err1")
            emitAllSuccess(flowOf("two", "three"))
            emitAllFailure(flowOf("err2"))
            emitAll(flowOf("ok", "bad")) { item ->
                if (item == "ok") success("mapped") else failure("failed")
            }
        }

        assertEquals(
            listOf(
                DataResult.success("one"),
                DataResult.failure("err1"),
                DataResult.success("two"),
                DataResult.success("three"),
                DataResult.failure("err2"),
                DataResult.success("mapped"),
                DataResult.failure("failed"),
            ),
            resultFlow.toList(),
        )
    }

    @Test
    fun buildFlowCatchingHandlesError() = runTest {
        val resultFlow = DataResult.buildFlowCatching<String, String>(
            handleException = { failure("caught:${it.message}") },
        ) {
            emitSuccess("cached")
            error("boom")
        }

        assertEquals(
            listOf(
                DataResult.success("cached"),
                DataResult.failure("caught:boom"),
            ),
            resultFlow.toList(),
        )
    }

    @Test
    fun buildFlowCatchingRethrows() = runTest {
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            DataResult.buildFlowCatching<String, String>(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
            ) {
                throw CancellationException("cancelled")
            }.toList()
        }
        assertFalse(handlerCalled)

        assertFailsWith<IllegalStateException> {
            DataResult.buildFlowCatching<String, String>(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
            ) {
                emitSuccess("value")
            }.collect {
                error("downstream-boom")
            }
        }
        assertFalse(handlerCalled)
    }

    @Test
    fun buildFlowCatchingHandlerError() = runTest {
        assertFailsWith<IllegalArgumentException> {
            DataResult.buildFlowCatching<String, String>(
                handleException = { throw IllegalArgumentException("handler-boom") },
            ) {
                error("source-boom")
            }.toList()
        }
    }
}
