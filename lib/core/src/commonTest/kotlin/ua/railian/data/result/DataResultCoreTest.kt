package ua.railian.data.result

import kotlin.test.Test
import kotlin.test.assertEquals

internal class DataResultCoreTest {

    @Test
    fun foldAndGetOrElseContracts() {
        val success: DataResult<String, String> = DataResult.success("ok")
        val failure: DataResult<String, String> = DataResult.failure("err")

        val folded = success.fold(
            onSuccess = { "s-$it" },
            onFailure = { "f-$it" },
        )
        assertEquals("s-ok", folded)

        var fallbackError: String? = null
        val fallback = failure.getOrElse {
            fallbackError = it
            "default-$it"
        }
        assertEquals("err", fallbackError)
        assertEquals("default-err", fallback)
    }
}
