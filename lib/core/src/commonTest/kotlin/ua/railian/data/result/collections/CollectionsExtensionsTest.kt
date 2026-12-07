package ua.railian.data.result.collections

import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals

internal class CollectionsExtensionsTest {

    @Test
    fun iterableValuesKeepsNull() {
        val results: List<DataResult<String?, String>> = listOf(
            DataResult.success("a"),
            DataResult.success(null),
            DataResult.failure("err"),
            DataResult.success("b"),
        )

        assertEquals(listOf("a", null, "b"), results.values)
    }

    @Test
    fun arrayValuesKeepsNull() {
        val results: Array<DataResult<String?, String>> = arrayOf(
            DataResult.success(null),
            DataResult.failure("err"),
            DataResult.success("ok"),
        )

        assertEquals(listOf(null, "ok"), results.values)
        assertEquals(2, results.filterIsSuccess().size)
        assertEquals(1, results.filterIsFailure().size)
    }

    @Test
    fun iterableErrorsKeepsNull() {
        val results: List<DataResult<String, String?>> = listOf(
            DataResult.failure("e1"),
            DataResult.failure(null),
            DataResult.success("ok"),
            DataResult.failure("e2"),
        )

        assertEquals(listOf("e1", null, "e2"), results.errors)
    }

    @Test
    fun arrayErrorsKeepsNull() {
        val results: Array<DataResult<String, String?>> = arrayOf(
            DataResult.failure(null),
            DataResult.success("ok"),
            DataResult.failure("e2"),
        )

        assertEquals(listOf(null, "e2"), results.errors)
    }
}
