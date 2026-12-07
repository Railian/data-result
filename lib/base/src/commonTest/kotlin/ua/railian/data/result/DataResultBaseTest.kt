package ua.railian.data.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class DataResultBaseTest {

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
}
