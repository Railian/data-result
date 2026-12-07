package ua.railian.data.result.safe

import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.success
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class SafeResultTest {

    @Test
    fun runCatchingHandlesError() {
        val result = DataResult.runCatching(
            handleException = { failure(it.message ?: "unknown") },
            block = { error("boom") },
        )

        assertTrue(result.isFailure())
        assertEquals("boom", result.error)
    }

    @Test
    fun runCatchingRethrowsCancel() {
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            DataResult.runCatching(
                handleException = {
                    handlerCalled = true
                    failure("should-not-happen")
                },
                block = { throw CancellationException("cancelled") },
            )
        }

        assertFalse(handlerCalled)
    }

    @Test
    fun buildCatchingRethrowsCancel() {
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            DataResult.buildCatching(
                handleException = {
                    handlerCalled = true
                    failure("should-not-happen")
                },
                builder = { throw CancellationException("cancelled") },
            )
        }

        assertFalse(handlerCalled)
    }

    @Test
    fun mapCatchingRethrowsCancel() {
        val initial: DataResult<String, String> = DataResult.success("ok")
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            initial.mapCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            )
        }
        assertFalse(handlerCalled)

        assertFailsWith<CancellationException> {
            initial.flatMapCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            )
        }
        assertFalse(handlerCalled)
    }

    @Test
    fun recoverCatchingCancel() {
        val initial: DataResult<String, String> = DataResult.failure("err")
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            initial.recoverCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            )
        }
        assertFalse(handlerCalled)

        assertFailsWith<CancellationException> {
            initial.flatRecoverCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            )
        }
        assertFalse(handlerCalled)
    }

    @Test
    fun transformCatchingCancel() {
        val initial: DataResult<String, String> = DataResult.success("ok")
        var handlerCalled = false

        assertFailsWith<CancellationException> {
            initial.transformCatching(
                handleException = {
                    handlerCalled = true
                    failure("handled")
                },
                transform = { throw CancellationException("cancelled") },
            )
        }

        assertFalse(handlerCalled)
    }
}
