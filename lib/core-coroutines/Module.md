# Module data-result-core-coroutines

Coroutines and [Flow][kotlinx.coroutines.flow.Flow] extensions for [DataResult][ua.railian.data.result.DataResult] built on top of `data-result-core`.

## Overview

`data-result-core-coroutines` extends `data-result-core` with coroutine and `Flow`
primitives — awaiting `Deferred` values as `DataResult`, filtering, extracting,
folding, observing side effects, and running terminal checks over `Flow<DataResult<T, E>>`.

```kotlin
val screenState: Flow<ScreenState> = profileFlow
    .onEachFailure { logger.warn("Profile load failed: $it") }
    .foldResult(
        onSuccess = { ScreenState.Content(it) },
        onFailure = { ScreenState.Error(it) },
    )
```

## What's included

- **`Deferred` interop:** `Deferred.awaitAsDataResult`
- **`Flow` collector helpers:** [DataResultFlowCollector][ua.railian.data.result.coroutines.DataResultFlowCollector]
  with `emitSuccess`, `emitFailure`, `emitAllSuccess`, `emitAllFailure`, `emitAll`
- **Filters:** `filterIsSuccess`, `filterIsFailure`, `skipSuccessIf`, `skipFailureIf`
- **Extractions & folding:** `values`, `errors`, `valuesOrDefault`, `valuesOrElse`, `foldResult`, `flattenResult`
- **Side effects:** `onEachSuccess`, `onEachFailure`
- **Terminal checks:** `anySuccess`, `anyFailure`, `allSuccess`, `allFailure`, `noneSuccess`, `noneFailure`

## Choosing sibling modules

- Add **`data-result-coroutines`** (`standard-coroutines`) for `buildFlow`, `mapResult`/`flatMapResult`,
  `combineAsync`, and `combineFlows`.
- Add **`data-result-safe-coroutines`** for `*Catching` flow builders, operators, and combinators.

# Package ua.railian.data.result.coroutines

Core coroutines and `Flow` utilities for `DataResult<T, E>`.
