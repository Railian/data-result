# Module data-result-core-coroutines

Coroutines and `Flow` primitives for `DataResult` built on top of `data-result-core`.

## When to use this module

Add `io.github.railian.data:data-result-core-coroutines` (exposes `data-result-core` and
`kotlinx-coroutines-core` transitively) when consuming or exposing `Flow<DataResult<T, E>>`
streams — awaiting `Deferred` tasks, filtering emissions, extracting values with fallbacks,
logging failures, or running terminal stream checks without pulling in full mapping or
combination operators.

## Key patterns

### Mapping a `Flow<DataResult<T, E>>` to UI state

```kotlin
val screenState: Flow<ScreenState> = profileFlow
    .onEachFailure { logger.warn("Profile load failed: $it") }
    .foldResult(
        onSuccess = { ScreenState.Content(it) },
        onFailure = { ScreenState.Error(it) },
    )
```

### Extracting values with a fallback on failure

```kotlin
val themeFlow: Flow<Theme> = remoteThemeFlow
    .onEachFailure { analytics.logThemeFallback(it) }
    .valuesOrDefault(Theme.System)
```

### Short-circuiting terminal checks on a stream

Terminal stream predicates are marked with
[ExperimentalDataResultApi][ua.railian.data.result.ExperimentalDataResultApi]
and require explicit opt-in:

```kotlin
@OptIn(ExperimentalDataResultApi::class)
suspend fun checkStreams() {
    val allUploaded: Boolean = uploadFlow.allSuccess()
    val hasCriticalError: Boolean =
        syncFlow.anyFailure { it is SyncError.CorruptedData }
}
```

## API quick reference

| Goal | API |
|---|---|
| Await a `Deferred<T>` as `DataResult` | [awaitAsDataResult][ua.railian.data.result.coroutines.awaitAsDataResult] |
| Emit typed results inside a flow collector | [DataResultFlowCollector][ua.railian.data.result.coroutines.DataResultFlowCollector] (`emitSuccess`, `emitFailure`, `emitAllSuccess`, `emitAllFailure`, `emitAll`) |
| Keep only successes or failures | [filterIsSuccess][ua.railian.data.result.coroutines.filterIsSuccess], [filterIsFailure][ua.railian.data.result.coroutines.filterIsFailure] |
| Drop matching successes or failures | [skipSuccessIf][ua.railian.data.result.coroutines.skipSuccessIf], [skipFailureIf][ua.railian.data.result.coroutines.skipFailureIf] |
| Extract values or errors from a flow | [values][ua.railian.data.result.coroutines.values], [errors][ua.railian.data.result.coroutines.errors], [valuesOrDefault][ua.railian.data.result.coroutines.valuesOrDefault], [valuesOrElse][ua.railian.data.result.coroutines.valuesOrElse] |
| Fold or unwrap nested result emissions | [foldResult][ua.railian.data.result.coroutines.foldResult], [flattenResult][ua.railian.data.result.coroutines.flattenResult] |
| Observe emissions without altering the stream | [onEachSuccess][ua.railian.data.result.coroutines.onEachSuccess], [onEachFailure][ua.railian.data.result.coroutines.onEachFailure] |
| Terminal stream predicates (short-circuiting, `@ExperimentalDataResultApi`) | [anySuccess][ua.railian.data.result.coroutines.anySuccess], [anyFailure][ua.railian.data.result.coroutines.anyFailure], [allSuccess][ua.railian.data.result.coroutines.allSuccess], [allFailure][ua.railian.data.result.coroutines.allFailure], [noneSuccess][ua.railian.data.result.coroutines.noneSuccess], [noneFailure][ua.railian.data.result.coroutines.noneFailure] |

## Contracts & guarantees

- **Cancellation-safe `awaitAsDataResult`** — [CancellationException][kotlin.coroutines.cancellation.CancellationException]
  is always rethrown and never passed to `handleException`.
- **Short-circuiting terminal checks (`@ExperimentalDataResultApi`)** — `any*`, `all*`, and `none*`
  require opting into [ExperimentalDataResultApi][ua.railian.data.result.ExperimentalDataResultApi]
  while their naming and semantics are finalized prior to `1.0.0`. They cancel upstream collection
  as soon as the boolean outcome is determined; consistent with Kotlin's `all` / `none`,
  `all*` and `none*` return `true` for an empty flow (vacuous truth), while `any*` returns `false`.
- **Lazy `Flow` operators** — all intermediate filtering, extraction, folding, and side-effect
  extensions preserve cold `Flow` semantics until collected.

# Package ua.railian.data.result.coroutines

Coroutines and [Flow][kotlinx.coroutines.flow.Flow] foundational helpers:
`Deferred` interop, [DataResultFlowCollector][ua.railian.data.result.coroutines.DataResultFlowCollector],
stream filtering, extractions, folding, side effects, and short-circuiting terminal predicates.

# Package ua.railian.data.result.coroutines.util

Internal [Flow][kotlinx.coroutines.flow.Flow] utility helpers shared across `data-result`
coroutines modules (marked with [InternalDataResultApi][ua.railian.data.result.InternalDataResultApi]).
