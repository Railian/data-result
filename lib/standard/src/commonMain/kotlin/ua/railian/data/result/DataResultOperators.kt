@file:OptIn(ExperimentalContracts::class)

package ua.railian.data.result

import ua.railian.data.result.DataResult.Factory
import ua.railian.data.result.DataResult.Success
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

//region Factory
/**
 * Runs [builder] with [Factory] as receiver so `success(...)` and `failure(...)`
 * can be called directly without the `DataResult.` prefix.
 *
 * Useful for multi-branch validation or mapping functions that return
 * several different `success` and `failure` outcomes.
 *
 * ```kotlin
 * fun validateAge(input: Int): DataResult<Int, AgeError> =
 *     DataResult.build {
 *         when {
 *             input < 0 -> failure(AgeError.Negative)
 *             input < 18 -> failure(AgeError.TooYoung)
 *             else -> success(input)
 *         }
 *     }
 * ```
 */
public inline fun <R, F> Factory.build(
    builder: Factory.() -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(builder, InvocationKind.EXACTLY_ONCE) }
    return builder()
}
//endregion

//region Transformations
/**
 * Maps a [Success] value with [transform];
 * returns [Failure][DataResult.Failure] unchanged.
 *
 * Useful for pure, non-failing transformations such as DTO-to-domain mapping
 * or extracting a field inside a pipeline. Use [flatMap] when the next step
 * can also fail.
 *
 * ```kotlin
 * val userName: DataResult<String, ApiError> =
 *     fetchUser(id).map { it.displayName }
 * ```
 *
 * @see flatMap when [transform] itself returns a [DataResult].
 * @see mapError
 */
public inline fun <R, T, E> DataResult<T, E>.map(
    transform: (value: T) -> R,
): DataResult<R, E> {
    contract { callsInPlace(transform, InvocationKind.AT_MOST_ONCE) }
    return flatMap { success(transform(it)) }
}

/**
 * Maps a [Success] value into a new [DataResult] with [transform];
 * returns [Failure][DataResult.Failure] unchanged.
 *
 * Useful for chaining dependent operations where each step may fail
 * (short-circuiting on the first failure). [transform] runs with [Factory]
 * in scope so `success(...)` and `failure(...)` can be called directly.
 *
 * ```kotlin
 * val permissions: DataResult<Permissions, AppError> =
 *     fetchUser(id).flatMap { user -> loadPermissions(user.roleId) }
 * ```
 *
 * @see map for non-failing value transformations.
 * @see flatMapError
 */
public inline fun <R, F, T, E : F> DataResult<T, E>.flatMap(
    transform: Factory.(value: T) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transform, InvocationKind.AT_MOST_ONCE) }
    @Suppress("UNCHECKED_CAST")
    return when {
        isFailure() -> this as DataResult<R, F>
        else -> Factory.transform(value)
    }
}

/**
 * Maps a [Failure][DataResult.Failure] error with [transform];
 * returns [Success] unchanged.
 *
 * Useful at architectural boundaries to translate low-level errors
 * (such as HTTP or database errors) into domain or UI error types.
 *
 * ```kotlin
 * val user: DataResult<User, ProfileError> =
 *     api.fetchUser(id).mapError { ProfileError.Network(it) }
 * ```
 *
 * @see flatMapError when error handling may recover into a [Success].
 * @see recover
 */
public inline fun <F, T, E> DataResult<T, E>.mapError(
    transform: (error: E) -> F,
): DataResult<T, F> {
    contract { callsInPlace(transform, InvocationKind.AT_MOST_ONCE) }
    return flatMapError { failure(transform(it)) }
}

/**
 * Maps a [Failure][DataResult.Failure] error into a new [DataResult] with [transform];
 * returns [Success] unchanged.
 *
 * Useful for fallback chains where recovery can itself fail — for example,
 * falling back to a local cache when a remote request fails.
 *
 * ```kotlin
 * val profile: DataResult<Profile, AppError> =
 *     remoteSource.fetchProfile(id)
 *         .flatMapError { localCache.readProfile(id) }
 * ```
 *
 * @see recover when the fallback always produces a value.
 * @see mapError
 */
public inline fun <R, F, T : R, E> DataResult<T, E>.flatMapError(
    transform: Factory.(error: E) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transform, InvocationKind.AT_MOST_ONCE) }
    @Suppress("UNCHECKED_CAST")
    return when {
        isSuccess() -> this as DataResult<R, F>
        else -> Factory.transform(error)
    }
}

/**
 * Recovers from a [Failure][DataResult.Failure] by mapping its error to a [Success] value
 * with [transform]; returns [Success] unchanged.
 *
 * Unlike [flatMapError], this guarantees a [Success] return type and is useful
 * when every failure can safely degrade to a fallback value while staying in
 * a [DataResult] pipeline.
 *
 * ```kotlin
 * val config: Success<AppConfig, ConfigError> =
 *     loadRemoteConfig().recover { AppConfig.Default }
 * ```
 *
 * @see flatMapError when recovery may still fail.
 * @see getOrElse to unwrap directly to a plain value.
 */
public inline fun <R, T : R, E> DataResult<T, E>.recover(
    transform: (error: E) -> R,
): Success<R, E> {
    contract { callsInPlace(transform, InvocationKind.AT_MOST_ONCE) }
    return flatMapError { success(transform(it)) } as Success<R, E>
}

/**
 * Applies [transform] to this [DataResult] as a whole, with [Factory] in scope.
 *
 * Useful when an operation needs to inspect or override the entire [DataResult]
 * regardless of whether it is [Success] or [Failure][DataResult.Failure] —
 * for example, applying an external guard or delegating to a shared result helper.
 *
 * ```kotlin
 * val profile = fetchProfile(id).transform { result ->
 *     if (session.isExpired) failure(AuthError.Expired) else result
 * }
 * ```
 *
 * @see fold to reduce into a non-[DataResult] type.
 * @see flatMap
 */
public inline fun <R, F, T, E> DataResult<T, E>.transform(
    transform: Factory.(result: DataResult<T, E>) -> DataResult<R, F>,
): DataResult<R, F> {
    contract { callsInPlace(transform, InvocationKind.EXACTLY_ONCE) }
    return Factory.transform(this)
}
//endregion
