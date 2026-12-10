@file:OptIn(ExperimentalDataResultApi::class)

package ua.railian.data.result.coroutines

import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import ua.railian.data.result.DataResult
import ua.railian.data.result.ExperimentalDataResultApi
import ua.railian.data.result.failure
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class FlowTerminalOperatorsTest {

    @Test
    fun anySuccessAndFailure() = runTest {
        val mixed = flowOf<DataResult<String, String>>(
            DataResult.failure("err"),
            DataResult.success("ok"),
        )
        val empty = emptyFlow<DataResult<String, String>>()

        assertTrue(mixed.anySuccess())
        assertTrue(mixed.anySuccess { it == "ok" })
        assertFalse(mixed.anySuccess { it == "nope" })
        assertTrue(mixed.anyFailure())
        assertTrue(mixed.anyFailure { it == "err" })
        assertFalse(mixed.anyFailure { it == "nope" })
        assertFalse(empty.anySuccess())
        assertFalse(empty.anyFailure())
    }

    @Test
    fun allSuccessAndFailure() = runTest {
        val successes = flowOf<DataResult<String, String>>(
            DataResult.success("a"),
            DataResult.success("ab"),
        )
        val failures = flowOf<DataResult<String, String>>(
            DataResult.failure("e1"),
            DataResult.failure("e2"),
        )
        val mixed = flowOf<DataResult<String, String>>(
            DataResult.success("a"),
            DataResult.failure("e1"),
        )
        val empty = emptyFlow<DataResult<String, String>>()

        assertTrue(successes.allSuccess())
        assertTrue(successes.allSuccess { it.startsWith("a") })
        assertFalse(successes.allSuccess { it.length > 1 })
        assertFalse(mixed.allSuccess())
        assertTrue(failures.allFailure())
        assertTrue(failures.allFailure { it.startsWith("e") })
        assertFalse(mixed.allFailure())
        assertTrue(empty.allSuccess())
        assertTrue(empty.allFailure())
    }

    @Test
    fun noneSuccessAndFailure() = runTest {
        val successes = flowOf<DataResult<String, String>>(
            DataResult.success("a"),
            DataResult.success("b"),
        )
        val failures = flowOf<DataResult<String, String>>(
            DataResult.failure("e1"),
            DataResult.failure("e2"),
        )

        assertTrue(successes.noneFailure())
        assertTrue(successes.noneSuccess { it == "c" })
        assertFalse(successes.noneSuccess())
        assertFalse(successes.noneSuccess { it == "a" })
        assertTrue(failures.noneSuccess())
        assertTrue(failures.noneFailure { it == "e3" })
        assertFalse(failures.noneFailure())
        assertFalse(failures.noneFailure { it == "e2" })
    }
}
