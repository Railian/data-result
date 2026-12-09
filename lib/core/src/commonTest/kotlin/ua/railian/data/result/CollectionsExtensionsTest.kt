package ua.railian.data.result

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

        assertEquals(listOf("a", null, "b"), results.values())
    }

    @Test
    fun arrayValuesKeepsNull() {
        val results: Array<DataResult<String?, String>> = arrayOf(
            DataResult.success(null),
            DataResult.failure("err"),
            DataResult.success("ok"),
        )

        assertEquals(listOf(null, "ok"), results.values())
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

        assertEquals(listOf("e1", null, "e2"), results.errors())
    }

    @Test
    fun arrayErrorsKeepsNull() {
        val results: Array<DataResult<String, String?>> = arrayOf(
            DataResult.failure(null),
            DataResult.success("ok"),
            DataResult.failure("e2"),
        )

        assertEquals(listOf(null, "e2"), results.errors())
    }

    @Test
    fun sequenceValuesKeepsNull() {
        val results: Sequence<DataResult<String?, String>> = sequenceOf(
            DataResult.success("a"),
            DataResult.success(null),
            DataResult.failure("err"),
            DataResult.success("b"),
        )

        assertEquals(listOf("a", null, "b"), results.values().toList())
        assertEquals(3, results.filterIsSuccess().count())
    }

    @Test
    fun sequenceErrorsKeepsNull() {
        val results: Sequence<DataResult<String, String?>> = sequenceOf(
            DataResult.failure("e1"),
            DataResult.failure(null),
            DataResult.success("ok"),
            DataResult.failure("e2"),
        )

        assertEquals(listOf("e1", null, "e2"), results.errors().toList())
        assertEquals(3, results.filterIsFailure().count())
    }

    @Test
    fun sequenceOperationsAreLazy() {
        var evaluated = 0
        val source = generateSequence(0) { it + 1 }.map { index ->
            evaluated++
            if (index % 2 == 0) DataResult.success(index) else DataResult.failure("e$index")
        }

        val firstTwoValues = source.values().take(2).toList()
        assertEquals(listOf(0, 2), firstTwoValues)
        assertEquals(3, evaluated)

        evaluated = 0
        val firstError = source.errors().first()
        assertEquals("e1", firstError)
        assertEquals(2, evaluated)
    }
}
