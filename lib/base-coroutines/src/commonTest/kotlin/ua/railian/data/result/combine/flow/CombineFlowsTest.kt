package ua.railian.data.result.combine.flow

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals

internal class CombineFlowsTest {

    @Test
    fun combineTwoFlowsValues() = runTest {
        val flow1 = flowOf<DataResult<String, String>>(DataResult.success("a"))
        val flow2 = flowOf<DataResult<String, String>>(
            DataResult.success("b"),
            DataResult.failure("err2"),
        )

        val actual = DataResult.combineFlows(flow1, flow2) { v1, v2 -> "$v1-$v2" }.toList()

        assertEquals(
            listOf(
                DataResult.success("a-b"),
                DataResult.failure("err2"),
            ),
            actual,
        )
    }

    @Test
    fun combineFlowsCollectsErrors() = runTest {
        val flow1 = flowOf<DataResult<String, String>>(DataResult.failure("e1"))
        val flow2 = flowOf<DataResult<String, String>>(DataResult.failure("e2"))

        val actual = DataResult.combineFlows(
            flow1 = flow1,
            flow2 = flow2,
            transformErrors = { errors -> errors.joinToString(",") },
            transformValues = { v1, v2 -> "$v1-$v2" },
        ).toList()

        assertEquals(listOf(DataResult.failure("e1,e2")), actual)
    }

    @Test
    fun combineIterableFlows() = runTest {
        val flows = listOf(
            flowOf<DataResult<String, String>>(DataResult.success("a")),
            flowOf<DataResult<String, String>>(DataResult.success("b")),
            flowOf<DataResult<String, String>>(DataResult.success("c")),
        )

        val actual = DataResult.combineFlows(flows) { it.joinToString("-") }.toList()

        assertEquals(listOf(DataResult.success("a-b-c")), actual)
    }

    @Test
    fun flatCombineFlowsTransforms() = runTest {
        val flow1 = flowOf<DataResult<String, String>>(DataResult.success("a"))
        val flow2 = flowOf<DataResult<String, String>>(DataResult.success("b"))

        val actual = DataResult.flatCombineFlows(
            flow1 = flow1,
            flow2 = flow2,
            transformErrors = { failure("err:${it.size}") },
            transformValues = { v1, v2 -> success("$v1+$v2") },
        ).toList()

        assertEquals(listOf(DataResult.success("a+b")), actual)
    }
}
