package ua.railian.data.result.safe.combine

import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.isFailure
import ua.railian.data.result.isSuccess
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class SafeCombineTest {

    @Test
    fun combineCatchingNullable() {
        var iterated = false
        val singleShot: Iterable<DataResult<String?, String?>> = Iterable {
            check(!iterated) { "Iterable was iterated more than once" }
            iterated = true
            listOf(
                DataResult.success("a"),
                DataResult.success(null),
            ).iterator()
        }

        val okResult = DataResult.combineCatching(
            results = singleShot,
            handleException = { failure("exc") },
            transformValues = { it },
        )
        assertTrue(okResult.isSuccess())
        assertEquals(listOf("a", null), okResult.value)

        val failResult = DataResult.flatCombineCatching(
            results = listOf(DataResult.success("a"), DataResult.failure(null)),
            handleException = { failure("exc") },
            transformValues = { success(it) },
        )
        assertTrue(failResult.isFailure())
        assertNull(failResult.error)
    }

    @Test
    fun combineCatchingContracts() {
        val captured: String
        val result = DataResult.combineCatching(
            result1 = DataResult.success("a"),
            result2 = DataResult.success("b"),
            handleException = { failure(it.message ?: "err") },
        ) { a, b ->
            captured = "$a-$b"
            captured
        }

        assertTrue(result.isSuccess())
        assertEquals("a-b", result.value)
    }
}
