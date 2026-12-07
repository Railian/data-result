package ua.railian.data.result.coroutines

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import ua.railian.data.result.DataResult
import ua.railian.data.result.failure
import ua.railian.data.result.success
import kotlin.test.Test
import kotlin.test.assertEquals

internal class BaseCoroutinesExtensionsTest {

    @Test
    fun buildFlowEmitsAllVariants() = runTest {
        val resultFlow = DataResult.buildFlow<String, String> {
            emitSuccess("one")
            emitFailure("err1")
            emitAllSuccess(flowOf("two", "three"))
            emitAllFailure(flowOf("err2"))
            emitAll(flowOf("ok", "bad")) { item ->
                if (item == "ok") success("mapped") else failure("failed")
            }
        }

        assertEquals(
            listOf(
                DataResult.success("one"),
                DataResult.failure("err1"),
                DataResult.success("two"),
                DataResult.success("three"),
                DataResult.failure("err2"),
                DataResult.success("mapped"),
                DataResult.failure("failed"),
            ),
            resultFlow.toList(),
        )
    }

    @Test
    fun valuesOrDefaultTransforms() = runTest {
        val source = flowOf<DataResult<String, String>>(
            DataResult.success("abc"),
            DataResult.failure("err"),
        )

        val values = source.valuesOrDefaultFlow("fallback") { it.uppercase() }.toList()

        assertEquals(listOf("ABC", "fallback"), values)
    }

    @Test
    fun mapAndFlatMapResult() = runTest {
        val source = flowOf<DataResult<String, String>>(
            DataResult.success("a"),
            DataResult.failure("err"),
        )

        val mapped = source.mapResult { "$it!" }.toList()
        val flatMapped = source.flatMapResult { value ->
            if (value == "a") failure("rejected") else success(value)
        }.toList()

        assertEquals(
            listOf(DataResult.success("a!"), DataResult.failure("err")),
            mapped,
        )
        assertEquals(
            listOf(DataResult.failure("rejected"), DataResult.failure("err")),
            flatMapped,
        )
    }

    @Test
    fun mapResultErrorTransforms() = runTest {
        val source = flowOf<DataResult<String, String>>(
            DataResult.success("ok"),
            DataResult.failure("err"),
        )

        val mapped = source.mapResultError { "mapped-$it" }.toList()

        assertEquals(
            listOf(DataResult.success("ok"), DataResult.failure("mapped-err")),
            mapped,
        )
    }

    @Test
    fun recoverAndFlatMapError() = runTest {
        val source = flowOf<DataResult<String, String>>(
            DataResult.success("ok"),
            DataResult.failure("err"),
        )

        val recovered = source.recoverResult { "fixed-$it" }.toList()
        val flatMappedError = source.flatMapResultError { error ->
            failure("wrapped-$error")
        }.toList()

        assertEquals(
            listOf(DataResult.success("ok"), DataResult.success("fixed-err")),
            recovered,
        )
        assertEquals(
            listOf(DataResult.success("ok"), DataResult.failure("wrapped-err")),
            flatMappedError,
        )
    }

    @Test
    fun transformResultMapsBoth() = runTest {
        val source = flowOf<DataResult<String, String>>(
            DataResult.success("ok"),
            DataResult.failure("err"),
        )

        val transformed = source.transformResult { result ->
            when (result) {
                is DataResult.Success -> failure("from-${result.value}")
                is DataResult.Failure -> success("from-${result.error}")
            }
        }.toList()

        assertEquals(
            listOf(DataResult.failure("from-ok"), DataResult.success("from-err")),
            transformed,
        )
    }

    @Test
    fun flatMapFlowHandlesStates() = runTest {
        val captured: String
        val okFlow = DataResult.success("x").flatMapFlow { value ->
            captured = value
            flowOf(success("$captured-1"), success("$captured-2"))
        }
        val failFlow = DataResult.failure("err").flatMapFlow<String, String, String, String> {
            error("should not run")
        }

        assertEquals(
            listOf(DataResult.success("x-1"), DataResult.success("x-2")),
            okFlow.toList(),
        )
        assertEquals(listOf(DataResult.failure("err")), failFlow.toList())
    }

    @Test
    fun flatMapLatestSwitchesFlow() = runTest {
        val source = flow {
            emit(DataResult.success("first"))
            delay(SHORT_DELAY_MS)
            emit(DataResult.success("second"))
            delay(LONG_DELAY_MS)
            emit(DataResult.failure("err"))
        }

        val actual = source.flatMapLatestResultFlow { value ->
            flow {
                emit(DataResult.success("$value-start"))
                delay(MEDIUM_DELAY_MS)
                emit(DataResult.success("$value-end"))
            }
        }.toList()

        assertEquals(
            listOf(
                DataResult.success("first-start"),
                DataResult.success("second-start"),
                DataResult.success("second-end"),
                DataResult.failure("err"),
            ),
            actual,
        )
    }

    private companion object {
        const val SHORT_DELAY_MS = 10L
        const val MEDIUM_DELAY_MS = 50L
        const val LONG_DELAY_MS = 100L
    }
}
