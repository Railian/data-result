package ua.railian.data.result

import ua.railian.data.result.combine.combine
import ua.railian.data.result.combine.flatCombine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class BaseCombineTest {

    @Test
    fun combineTwoWithNullError() {
        val first: DataResult<String, String?> = DataResult.failure(null)
        val second: DataResult<String, String?> = DataResult.success("ok")

        val combined = DataResult.combine(first, second) { a, b -> "$a-$b" }

        assertTrue(combined.isFailure())
        assertNull(combined.error)
    }

    @Test
    fun combineIterableKeepsNull() {
        val results: List<DataResult<String?, String>> = listOf(
            DataResult.success("a"),
            DataResult.success(null),
            DataResult.success("b"),
        )

        val combined = DataResult.combine(results) { it }

        assertTrue(combined.isSuccess())
        assertEquals(listOf("a", null, "b"), combined.value)
    }

    @Test
    fun combineIterableNullError() {
        val results: List<DataResult<String, String?>> = listOf(
            DataResult.success("a"),
            DataResult.failure(null),
            DataResult.success("b"),
        )

        val combined = DataResult.combine(results) { it }

        assertTrue(combined.isFailure())
        assertNull(combined.error)
    }

    @Test
    fun flatCombineSinglePassOk() {
        val singleShot = singleShotIterable(
            DataResult.success("a"),
            DataResult.success("b"),
        )

        val combined = DataResult.flatCombine(
            results = singleShot,
            transformErrors = { failure(it) },
            transformValues = { success(it) },
        )

        assertTrue(combined.isSuccess())
        assertEquals(listOf("a", "b"), combined.value)
    }

    @Test
    fun flatCombineSinglePassFail() {
        val singleShot = singleShotIterable<String, String?>(
            DataResult.success("a"),
            DataResult.failure(null),
            DataResult.failure("err"),
        )

        val combined = DataResult.flatCombine(
            results = singleShot,
            transformErrors = { failure(it) },
            transformValues = { success(it) },
        )

        assertTrue(combined.isFailure())
        assertEquals(listOf(null, "err"), combined.error)
    }

    @Test
    fun combineContracts() {
        val captured: String
        val result = DataResult.combine(
            DataResult.success("a"),
            DataResult.success("b"),
        ) { a, b ->
            captured = "$a-$b"
            captured
        }

        assertTrue(result.isSuccess())
        assertEquals("a-b", result.value)
    }

    private fun <T, E> singleShotIterable(
        vararg items: DataResult<T, E>,
    ): Iterable<DataResult<T, E>> {
        var iterated = false
        return Iterable {
            check(!iterated) { "Iterable was iterated more than once" }
            iterated = true
            items.iterator()
        }
    }
}
