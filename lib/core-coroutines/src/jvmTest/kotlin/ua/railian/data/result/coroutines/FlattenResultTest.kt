package ua.railian.data.result.coroutines

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals

internal class FlattenResultTest {

    @Test
    fun flattenResultUnwrapsNested() = runBlocking {
        val flow = flowOf<DataResult<DataResult<String?, String?>, String?>>(
            DataResult.success(DataResult.success("ok")),
            DataResult.success(DataResult.success(null)),
            DataResult.success(DataResult.failure(null)),
            DataResult.failure("outer"),
        )

        val actual = flow.flattenResult().toList()

        assertEquals(
            listOf(
                DataResult.success("ok"),
                DataResult.success(null),
                DataResult.failure(null),
                DataResult.failure("outer"),
            ),
            actual,
        )
    }
}
