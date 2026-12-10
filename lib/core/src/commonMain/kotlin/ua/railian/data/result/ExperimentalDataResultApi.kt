package ua.railian.data.result

/**
 * Marks declarations that are part of an experimental `data-result` API.
 *
 * Behavior, naming, or signatures of annotated declarations may change or be removed
 * in future releases before stabilization. Callers must explicitly opt in with
 * `@OptIn(ExperimentalDataResultApi::class)`.
 */
@MustBeDocumented
@RequiresOptIn(
    message = "This DataResult API is experimental and may change or be removed in future releases.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
public annotation class ExperimentalDataResultApi
