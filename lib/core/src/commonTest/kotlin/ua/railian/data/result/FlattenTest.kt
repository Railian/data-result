package ua.railian.data.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class FlattenTest {

    @Test
    fun flattenNestedNullValue() {
        val nested: DataResult<DataResult<String?, String?>, String?> =
            DataResult.success(DataResult.success(null))

        val flattened = nested.flatten()

        assertTrue(flattened.isSuccess())
        assertNull(flattened.value)
    }

    @Test
    fun flattenOuterNullError() {
        val nested: DataResult<DataResult<String, String?>, String?> =
            DataResult.failure(null)

        val flattened = nested.flatten()

        assertTrue(flattened.isFailure())
        assertNull(flattened.error)
    }

    @Test
    fun flattenInnerNullError() {
        val nested: DataResult<DataResult<String, String?>, String?> =
            DataResult.success(DataResult.failure(null))

        val flattened = nested.flatten()

        assertTrue(flattened.isFailure())
        assertNull(flattened.error)
    }

    @Test
    fun flattenInfersCommonErrorType() {
        val nested: DataResult<DataResult<String, IllegalArgumentException>, IllegalStateException> =
            DataResult.success(DataResult.failure(IllegalArgumentException("inner")))

        val flattened: DataResult<String, RuntimeException> = nested.flatten()

        assertTrue(flattened.isFailure())
        assertEquals("inner", flattened.error.message)
    }
}
