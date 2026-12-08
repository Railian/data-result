package ua.railian.data.result

/**
 * Marks declarations that are internal to `data-result` modules and shared across module
 * boundaries. Not intended for direct external use and subject to change without notice.
 */
@RequiresOptIn(
    message = "Internal DataResult API shared across library modules; not intended for direct external use.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
public annotation class InternalDataResultApi
