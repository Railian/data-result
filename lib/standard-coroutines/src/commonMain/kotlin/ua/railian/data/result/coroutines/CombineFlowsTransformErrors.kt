package ua.railian.data.result.coroutines

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine as kotlinCombine
import ua.railian.data.result.DataResult
import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.combine
import ua.railian.data.result.flatCombine

//region combine
/**
 * Combines the latest emissions of [flow1] and [flow2] with [transformValues] when both succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 *
 * Useful for reactive forms or live status dashboards where every failing stream
 * should be surfaced together rather than hiding behind the first error.
 *
 * ```kotlin
 * val formFlow: Flow<DataResult<Credentials, FormError>> =
 *     DataResult.combineFlows(
 *         flow1 = emailValidationFlow,    // Failure(FieldError.InvalidEmail)
 *         flow2 = passwordValidationFlow, // Failure(FieldError.WeakPassword)
 *         transformErrors = { FormError.ValidationFailed(it) },
 *     ) { email, password -> Credentials(email, password) }
 * ```
 *
 * @see flatCombineFlows when value or error mapping itself returns a [DataResult].
 */
public inline fun <R, F, T1, T2, E> Factory.combineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2) -> R,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2,
    ) { result1, result2 ->
        combine(
            result1 = result1,
            result2 = result2,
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
 */
public inline fun <R, F, T1, T2, T3, E> Factory.combineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3) -> R,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2, flow3,
    ) { result1, result2, result3 ->
        combine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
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
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.combineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3, T4) -> R,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2, flow3, flow4,
    ) { result1, result2, result3, result4 ->
        combine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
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
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.combineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3, T4, T5) -> R,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2, flow3, flow4, flow5,
    ) { result1, result2, result3, result4, result5 ->
        combine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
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
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.combineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    flow6: Flow<DataResult<T6, E>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (T1, T2, T3, T4, T5, T6) -> R,
): Flow<DataResult<R, F>> {
    return combineSixFlows(
        flow1, flow2, flow3, flow4, flow5, flow6,
    ) { result1, result2, result3, result4, result5, result6 ->
        combine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
            result6 = result6,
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
 * @see flatCombineFlows
 */
public inline fun <R, F, T, E> Factory.combineFlows(
    flows: Iterable<Flow<DataResult<T, E>>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (List<T>) -> R,
): Flow<DataResult<R, F>> {
    return kotlinCombine(flows) { results ->
        combine(
            results = results,
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}

/**
 * Combines the latest emissions of all [flows] with [transformValues] when all succeed;
 * otherwise aggregates all errors in argument order with [transformErrors].
 */
public inline fun <R, F, T, E> Factory.combineFlows(
    vararg flows: Flow<DataResult<T, E>>,
    crossinline transformErrors: suspend (List<E>) -> F,
    crossinline transformValues: suspend (List<T>) -> R,
): Flow<DataResult<R, F>> {
    return kotlinCombine(*flows) { results ->
        combine(
            results = results,
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}
//endregion

//region flatCombine
/**
 * Combines the latest emissions of [flow1] and [flow2] into a [DataResult]
 * with [transformValues] when both succeed; otherwise maps all errors in argument
 * order into a [DataResult] with [transformErrors].
 *
 * Useful when combining values can itself fail, or when accumulated errors can
 * recover into a [DataResult.Success]. Both lambdas run with [Factory] in scope.
 *
 * @see combineFlows when both lambdas return plain values and errors.
 */
public inline fun <R, F, T1, T2, E> Factory.flatCombineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2,
    ) { result1, result2 ->
        flatCombine(
            result1 = result1,
            result2 = result2,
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
 */
public inline fun <R, F, T1, T2, T3, E> Factory.flatCombineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2, flow3,
    ) { result1, result2, result3 ->
        flatCombine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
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
 */
public inline fun <R, F, T1, T2, T3, T4, E> Factory.flatCombineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3, T4) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2, flow3, flow4,
    ) { result1, result2, result3, result4 ->
        flatCombine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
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
 */
public inline fun <R, F, T1, T2, T3, T4, T5, E> Factory.flatCombineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3, T4, T5) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return kotlinCombine(
        flow1, flow2, flow3, flow4, flow5,
    ) { result1, result2, result3, result4, result5 ->
        flatCombine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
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
 */
public inline fun <R, F, T1, T2, T3, T4, T5, T6, E> Factory.flatCombineFlows(
    flow1: Flow<DataResult<T1, E>>,
    flow2: Flow<DataResult<T2, E>>,
    flow3: Flow<DataResult<T3, E>>,
    flow4: Flow<DataResult<T4, E>>,
    flow5: Flow<DataResult<T5, E>>,
    flow6: Flow<DataResult<T6, E>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(T1, T2, T3, T4, T5, T6) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return combineSixFlows(
        flow1, flow2, flow3, flow4, flow5, flow6,
    ) { result1, result2, result3, result4, result5, result6 ->
        flatCombine(
            result1 = result1,
            result2 = result2,
            result3 = result3,
            result4 = result4,
            result5 = result5,
            result6 = result6,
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
 */
public inline fun <R, F, T, E> Factory.flatCombineFlows(
    flows: Iterable<Flow<DataResult<T, E>>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return kotlinCombine(flows) { results ->
        flatCombine(
            results = results,
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}

/**
 * Combines the latest emissions of all [flows] into a [DataResult] with [transformValues] when all succeed;
 * otherwise maps all errors in argument order into a [DataResult] with [transformErrors].
 */
public inline fun <R, F, T, E> Factory.flatCombineFlows(
    vararg flows: Flow<DataResult<T, E>>,
    crossinline transformErrors: suspend Factory.(List<E>) -> DataResult<R, F>,
    crossinline transformValues: suspend Factory.(List<T>) -> DataResult<R, F>,
): Flow<DataResult<R, F>> {
    return kotlinCombine(*flows) { results ->
        flatCombine(
            results = results,
            transformErrors = { transformErrors(it) },
            transformValues = { transformValues(it) },
        )
    }
}
//endregion

/**
 * Returns a [Flow] whose values are generated with [transform] function by combining
 * the most recently emitted values by each flow.
 */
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
): Flow<R> = kotlinCombine(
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
