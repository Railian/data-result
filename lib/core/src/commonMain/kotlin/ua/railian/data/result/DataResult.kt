@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result

import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.DataResult.Failure
import ua.railian.data.result.DataResult.Success
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.cancellation.CancellationException

/**
 * Represents the outcome of an operation:
 * either a [Success] holding a value of type [T]
 * or a [Failure] holding a typed error of type [E].
 *
 * Unlike Kotlin's built-in [Result], errors are modeled explicitly with [E]
 * instead of untyped [Throwable]s, making failure cases exhaustive in `when`
 * expressions and composable across layers without losing type safety.
 *
 * @see Success
 * @see Failure
 * @see Factory
 */
public sealed interface DataResult<out T, out E> {

    /**
     * Successful [DataResult] holding [value].
     *
     * Created via [Factory.success] or [Factory.typedSuccess].
     */
    @ConsistentCopyVisibility
    public data class Success<out T, out E> internal constructor(
        public val value: T,
    ) : DataResult<T, E>

    /**
     * Failed [DataResult] holding [error].
     *
     * Created via [Factory.failure] or [Factory.typedFailure].
     */
    @ConsistentCopyVisibility
    public data class Failure<out T, out E> internal constructor(
        public val error: E,
    ) : DataResult<T, E>

    /**
     * Namespace for creating and combining [DataResult] instances
     * (e.g., [success], [failure], [typedSuccess], [typedFailure],
     * and module-specific builders).
     *
     * Also passed as the receiver of `flat*` and builder lambdas
     * so factory calls can be written without the `DataResult.` prefix.
     */
    public companion object Factory
}

//region Factory
/**
 * Creates a [Success] holding [value].
 *
 * @see typedSuccess when the error type `E` must be specified explicitly.
 */
public fun <T> Factory.success(value: T): Success<T, Nothing> = Success(value)

/**
 * Creates a [Failure] holding [error].
 *
 * @see typedFailure when the value type `T` must be specified explicitly.
 */
public fun <E> Factory.failure(error: E): Failure<Nothing, E> = Failure(error)

/**
 * Creates a [Success] holding [value] with an explicit error type [E].
 *
 * Unlike [success] (which returns `Success<T, Nothing>`), this fixes [E] at the
 * call site when Kotlin cannot infer it — for example, in generic helpers,
 * chained extensions, or test fixtures.
 *
 * ```kotlin
 * val result = DataResult.typedSuccess<String, AppError>("initial")
 * val error: AppError? = result.errorOrNull() // typed as AppError?, not Nothing?
 * ```
 *
 * @see success
 * @see typedFailure
 */
public fun <T, E> Factory.typedSuccess(value: T): Success<T, E> = Success(value)

/**
 * Creates a [Failure] holding [error] with an explicit value type [T].
 *
 * Unlike [failure] (which returns `Failure<Nothing, E>`), this fixes [T] at the
 * call site when Kotlin cannot infer it — for example, in generic helpers,
 * chained extensions, or test fixtures.
 *
 * ```kotlin
 * val result = DataResult.typedFailure<String, AppError>(AppError.Offline)
 * val value: String? = result.getOrNull() // typed as String?, not Nothing?
 * ```
 *
 * @see failure
 * @see typedSuccess
 */
public fun <T, E> Factory.typedFailure(error: E): Failure<T, E> = Failure(error)

/**
 * Converts a Kotlin [Result] into a [DataResult],
 * mapping a thrown exception via [handleException].
 *
 * Bridges `kotlin.runCatching` or third-party [Result]-based APIs into typed
 * error handling. [handleException] runs with [Factory] in scope, so it can
 * either wrap the exception in a [Failure] or recover into a [Success].
 *
 * - Rethrows [CancellationException] without invoking [handleException].
 * - Rethrows any exception thrown by [handleException].
 *
 * ```kotlin
 * val parsed: DataResult<Int, AppError> = runCatching { raw.toInt() }
 *     .toDataResult { failure(AppError.Unexpected(it)) }
 *
 * val fallback: DataResult<Int, AppError> = runCatching { raw.toInt() }
 *     .toDataResult { success(0) } // can also recover into Success
 * ```
 */
public inline fun <R, F, T : R> Result<T>.toDataResult(
    handleException: Factory.(Throwable) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(handleException, InvocationKind.AT_MOST_ONCE) }
    return fold(
        onSuccess = { Factory.success(it) },
        onFailure = {
            if (it is CancellationException) throw it
            Factory.handleException(it)
        },
    )
}
//endregion

//region Checks
/**
 * Returns `true` if this is a [Success],
 * smart-casting to [Success] on `true` and [Failure] on `false`.
 *
 * Because of the Kotlin contract, both branches of an `if (result.isSuccess())`
 * check gain direct access to `.value` and `.error` without extra casts.
 *
 * ```kotlin
 * val message = if (result.isSuccess()) {
 *     "Hello, ${result.value}" // smart-cast to Success
 * } else {
 *     "Failed: ${result.error}" // smart-cast to Failure
 * }
 * ```
 *
 * @see isFailure
 */
public fun <T, E> DataResult<T, E>.isSuccess(): Boolean {
    contract {
        returns(true) implies (this@isSuccess is Success<T, E>)
        returns(false) implies (this@isSuccess is Failure<T, E>)
    }
    return this is Success<T, E>
}

/**
 * Returns `true` if this is a [Failure],
 * smart-casting to [Failure] on `true` and [Success] on `false`.
 *
 * Pairs cleanly with early returns: after `if (result.isFailure()) return`,
 * `result` is smart-cast to [Success] for the rest of the block.
 *
 * ```kotlin
 * if (result.isFailure()) {
 *     logger.warn("Failed: ${result.error}") // smart-cast to Failure
 *     return
 * }
 * render(result.value) // smart-cast to Success
 * ```
 *
 * @see isSuccess
 */
public fun <T, E> DataResult<T, E>.isFailure(): Boolean {
    contract {
        returns(true) implies (this@isFailure is Failure<T, E>)
        returns(false) implies (this@isFailure is Success<T, E>)
    }
    return this is Failure<T, E>
}
//endregion

//region Extractions
/**
 * Returns the error if this is a [Failure],
 * or `null` if it is a [Success].
 *
 * @see getOrNull
 * @see fold
 */
public fun <T, E> DataResult<T, E>.errorOrNull(): E? = when (this) {
    is Success -> null
    is Failure -> error
}

/**
 * Returns the value if this is a [Success],
 * or `null` if it is a [Failure].
 *
 * @see errorOrNull
 * @see getOrDefault
 * @see getOrElse
 */
public fun <T, E> DataResult<T, E>.getOrNull(): T? = when (this) {
    is Success -> value
    is Failure -> null
}

/**
 * Returns the value if this is a [Success],
 * or [defaultValue] if it is a [Failure].
 *
 * [defaultValue] is evaluated eagerly; use [getOrElse]
 * to compute a fallback lazily or inspect the error.
 *
 * @see getOrElse
 * @see getOrNull
 */
public fun <R, T : R, E> DataResult<T, E>.getOrDefault(
    defaultValue: R,
): R = when (this) {
    is Success -> value
    is Failure -> defaultValue
}

/**
 * Returns the value if this is a [Success],
 * or computes a fallback from the error with [onFailure].
 *
 * Unlike [getOrDefault], [onFailure] is only invoked on [Failure] and receives
 * the typed error [E], allowing error-dependent fallbacks or non-local returns.
 *
 * ```kotlin
 * val displayName = userResult.getOrElse { error ->
 *     when (error) {
 *         UserError.Offline -> "Guest (offline)"
 *         UserError.NotFound -> "Unknown user"
 *     }
 * }
 * ```
 *
 * @see getOrDefault
 * @see fold
 */
public inline fun <R, T : R, E> DataResult<T, E>.getOrElse(
    onFailure: (error: E) -> R,
): R {
    contract { callsInPlace(onFailure, InvocationKind.AT_MOST_ONCE) }
    return when (this) {
        is Success -> value
        is Failure -> onFailure(error)
    }
}

/**
 * Applies [onSuccess] to the value or [onFailure] to the error
 * and returns the result.
 *
 * Useful at boundaries (such as UI state mapping or response rendering)
 * where both outcomes must be reduced to a single type [R].
 *
 * ```kotlin
 * val uiState = userResult.fold(
 *     onSuccess = { UiState.Content(it) },
 *     onFailure = { UiState.Error(it) },
 * )
 * ```
 *
 * @see getOrElse when only the failure branch needs a fallback.
 */
public inline fun <R, T, E> DataResult<T, E>.fold(
    onSuccess: (value: T) -> R,
    onFailure: (error: E) -> R,
): R {
    contract {
        callsInPlace(onSuccess, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onFailure, InvocationKind.AT_MOST_ONCE)
    }
    return when (this) {
        is Success -> onSuccess(value)
        is Failure -> onFailure(error)
    }
}
//endregion

//region Transformations
/**
 * Unwraps a nested [DataResult] into a single level,
 * preserving either the inner result or the outer [Failure].
 *
 * Both inner error type [E1] and outer error type [E2]
 * are widened to their common supertype [F].
 *
 * ```kotlin
 * val nested: DataResult<DataResult<User, ParseError>, NetworkError> =
 *     fetchAndParse()
 * val flat: DataResult<User, AppError> = nested.flatten()
 * ```
 */
public fun <T, E1, E2, F> DataResult<DataResult<T, E1>, E2>.flatten(
): DataResult<T, F> where E1 : F, E2 : F {
    return when (this) {
        is Success -> value
        is Failure -> Factory.failure(error)
    }
}
//endregion

//region Side effects
/**
 * Runs [action] on the value if this is a [Success]
 * and returns the original [DataResult] unchanged.
 *
 * Intended for side effects like logging, analytics, or caching
 * inside a chain without breaking the fluent pipeline.
 *
 * ```kotlin
 * loadUser(id)
 *     .onSuccess { cache.put(id, it) }
 *     .onFailure { logger.warn("Load failed: $it") }
 * ```
 *
 * @see onFailure
 */
@IgnorableReturnValue
public inline fun <T, E> DataResult<T, E>.onSuccess(
    action: Success<T, E>.(value: T) -> Unit,
): DataResult<T, E> {
    contract { callsInPlace(action, InvocationKind.AT_MOST_ONCE) }
    if (isSuccess()) action(value)
    return this
}

/**
 * Runs [action] on the error if this is a [Failure]
 * and returns the original [DataResult] unchanged.
 *
 * Intended for side effects like error logging or metrics reporting
 * inside a chain without altering the returned [DataResult].
 *
 * ```kotlin
 * loadUser(id)
 *     .onFailure { metrics.recordError(it) }
 *     .onSuccess { cache.put(id, it) }
 * ```
 *
 * @see onSuccess
 */
@IgnorableReturnValue
public inline fun <T, E> DataResult<T, E>.onFailure(
    action: Failure<T, E>.(error: E) -> Unit,
): DataResult<T, E> {
    contract { callsInPlace(action, InvocationKind.AT_MOST_ONCE) }
    if (isFailure()) action(error)
    return this
}
//endregion
