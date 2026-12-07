package ua.railian.data.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class DataResultOperatorsTest {

    @Test
    fun buildContractInitVal() {
        val initialized: String
        val result = DataResult.build<String, String> {
            initialized = "built"
            success(initialized)
        }

        assertEquals("built", initialized)
        assertTrue(result.isSuccess())
        assertEquals("built", result.value)
    }

    @Test
    fun mapErrorTransformsFailure() {
        val captured: String
        val failure: DataResult<Int, String> = DataResult.failure("err")

        val mapped = failure.mapError { error ->
            captured = "mapped-$error"
            captured
        }

        assertTrue(mapped.isFailure())
        assertEquals("mapped-err", mapped.error)
    }

    @Test
    fun mapErrorSkipsSuccess() {
        val success: DataResult<String, String> = DataResult.success("ok")
        var transformCalled = false

        val mapped = success.mapError {
            transformCalled = true
            "mapped-$it"
        }

        assertFalse(transformCalled)
        assertTrue(mapped.isSuccess())
        assertEquals("ok", mapped.value)
    }

    @Test
    fun mapErrorHandlesNullAndThrows() {
        val nullFailure: DataResult<String, String?> = DataResult.failure(null)
        val mapped = nullFailure.mapError { it?.uppercase() }
        assertTrue(mapped.isFailure())
        assertNull(mapped.error)

        val failure: DataResult<String, String> = DataResult.failure("err")
        assertFailsWith<IllegalStateException> {
            failure.mapError { error("boom-$it") }
        }
    }
}
