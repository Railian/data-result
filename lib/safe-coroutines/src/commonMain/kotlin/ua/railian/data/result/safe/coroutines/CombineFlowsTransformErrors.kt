package ua.railian.data.result.safe.coroutines

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.safe.combineCatching
import ua.railian.data.result.safe.flatCombineCatching

//region combineFlowsCatching
/**
 * Combines the latest emissions of [flow1] and [flow2] with [transformValues] when both succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * Useful for reactive forms or live inputs where all errors should be surfaced
 * together and combining values or errors may throw.
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * ```kotlin
 * val scheduleFlow: Flow<DataResult<Schedule, ScheduleError>> =
 *     DataResult.combineFlowsCatching(
 *         flow1 = dateFlow,     // Failure(InputError.InvalidDate)
 *         flow2 = timezoneFlow, // Failure(InputError.InvalidZone)
 *         transformValues = { date, zone -> parseSchedule(date, zone) },
 *         transformErrors = { ScheduleError.InvalidInputs(it) },
 *         handleException = { failure(ScheduleError.ParseFailed(it)) },
 *     )
 * ```
 *
 * @see flatCombineFlowsCatching when value or error mapping itself returns a [DataResult].
 */
public inline fun <R, F, T1, T2, E> Factory.combineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2) -> R,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2,
    ) { result1, result2 ->
        combineCatching(
            result1 = result1,
            result2 = result2,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2 ->
                transformValues(v1, v2)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1], [flow2], and [flow3] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, E> Factory.combineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3) -> R,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2, flow3,
    ) { result1, result2, result3 ->
        combineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3 ->
                transformValues(v1, v2, v3)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1]..[flow4] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.combineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3, T4) -> R,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2, flow3, flow4,
    ) { result1, result2, result3, result4 ->
        combineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3, v4 ->
                transformValues(v1, v2, v3, v4)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1]..[flow5] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.combineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3, T4, T5) -> R,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2, flow3, flow4, flow5,
    ) { result1, result2, result3, result4, result5 ->
        combineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3, v4, v5 ->
                transformValues(v1, v2, v3, v4, v5)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1]..[flow6] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.combineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    flow6: Flow<DataResult<T6, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3, T4, T5, T6) -> R,
): Flow<DataResult<R, F>> {
    return combineSixFlows(
        flow1, flow2, flow3, flow4, flow5, flow6,
    ) { result1, result2, result3, result4, result5, result6 ->
        combineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
            result6 = result6,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3, v4, v5, v6 ->
                transformValues(v1, v2, v3, v4, v5, v6)
            },
        )
    }
}

/**
 * Combines the latest emissions of all [flows] with [transformValues] when all succeed;
 * otherwise aggregates all errors in iteration order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see flatCombineFlowsCatching
 */
public inline fun <R, F, T, E> Factory.combineFlowsCatching(
    flows: Iterable<Flow<DataResult<T, E>>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (List<T>) -> R,
): Flow<DataResult<R, F>> {
    return combine(flows) { results ->
        combineCatching(
            results = results,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}

/**
 * Combines the latest emissions of all [flows] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E> Factory.combineFlowsCatching(
    vararg flows: Flow<DataResult<T, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (List<T>) -> R,
): Flow<DataResult<R, F>> {
    return combine(*flows) { results ->
        combineCatching(
            results = results,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}
//endregion

//region flatCombineFlowsCatching
/**
 * Combines the latest emissions of [flow1] and [flow2] into a [DataResult] with [transformValues]
 * when both succeed; otherwise maps all errors in argument order into a [DataResult]
 * with [transformErrors].
 *
 * Useful when combining values or mapping accumulated errors can both produce
 * a typed [DataResult] and throw. Both lambdas run with [Factory] in scope.
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 *
 * @see combineFlowsCatching when both lambdas return plain values and errors.
 */
public inline fun <R, F, T1, T2, E> Factory.flatCombineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2,
    ) { result1, result2 ->
        flatCombineCatching(
            result1 = result1,
            result2 = result2,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2 ->
                transformValues(v1, v2)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1], [flow2], and [flow3] into a [DataResult] with [transformValues]
 * when all succeed; otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, E> Factory.flatCombineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2, flow3,
    ) { result1, result2, result3 ->
        flatCombineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3 ->
                transformValues(v1, v2, v3)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1]..[flow4] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.flatCombineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2, flow3, flow4,
    ) { result1, result2, result3, result4 ->
        flatCombineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3, v4 ->
                transformValues(v1, v2, v3, v4)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1]..[flow5] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.flatCombineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combine(
        flow1, flow2, flow3, flow4, flow5,
    ) { result1, result2, result3, result4, result5 ->
        flatCombineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3, v4, v5 ->
                transformValues(v1, v2, v3, v4, v5)
            },
        )
    }
}

/**
 * Combines the latest emissions of [flow1]..[flow6] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.flatCombineFlowsCatching(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    flow6: Flow<DataResult<T6, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combineSixFlows(
        flow1, flow2, flow3, flow4, flow5, flow6,
    ) { result1, result2, result3, result4, result5, result6 ->
        flatCombineCatching(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
            result6 = result6,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { v1, v2, v3, v4, v5, v6 ->
                transformValues(v1, v2, v3, v4, v5, v6)
            },
        )
    }
}

/**
 * Combines the latest emissions of all [flows] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in iteration order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E> Factory.flatCombineFlowsCatching(
    flows: Iterable<Flow<DataResult<T, E>>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combine(flows) { results ->
        flatCombineCatching(
            results = results,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}

/**
 * Combines the latest emissions of all [flows] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 *
 * - Delegates exceptions thrown by [transformValues] or [transformErrors] to [handleException].
 * - Rethrows [CancellationException][kotlin.coroutines.cancellation.CancellationException]
 *   and exceptions from [handleException].
 */
public inline fun <R, F, T, E> Factory.flatCombineFlowsCatching(
    vararg flows: Flow<DataResult<T, E>>,
    crossinline handleException: suspend Factory.(Throwable) -> DataResult<R, F>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combine(*flows) { results ->
        flatCombineCatching(
            results = results,
            handleException = { handleException(it) },
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}
//endregion

@PublishedApi
@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, R> combineSixFlows(
    flow: Flow<T1>,
    flow2: Flow<T2>,
    flow3: Flow<T3>,
    flow4: Flow<T4>,
    flow5: Flow<T5>,
    flow6: Flow<T6>,
    transform: suspend (T1, T2, T3, T4, T5, T6) -> R,
): Flow<R> = combine(
    flow, flow2, flow3, flow4, flow5, flow6,
) { args: Array<*> ->
    @Suppress("MagicNumber")
    transform(
        args[0] as T1,
        args[1] as T2,
        args[2] as T3,
        args[3] as T4,
        args[4] as T5,
        args[5] as T6,
    )
}
