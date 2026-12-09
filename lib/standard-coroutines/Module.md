# Module data-result-coroutines

Standard [Flow][kotlinx.coroutines.flow.Flow] operators, parallel `combineAsync`, and reactive `combineFlows` for [DataResult][ua.railian.data.result.DataResult].

## Overview

`data-result-coroutines` brings the full transformation and combination API of
`data-result` to coroutines and `Flow`. Operators in this module do not swallow
exceptions — any thrown exception propagates normally.

```kotlin
val dashboard: DataResult<Dashboard, ApiError> = DataResult.combineAsync(
    result1 = { profileRepo.fetch(userId) },
    result2 = { feedRepo.fetchLatest(userId) },
) { profile, feed -> Dashboard(profile, feed) }
```

## What's included

- **Flow builder:** `DataResult.buildFlow`
- **Flow transformations:** `mapResult`, `flatMapResult`, `mapErrorResult`,
  `flatMapErrorResult`, `recoverResult`, `transformResult`
- **Flow switching:** `DataResult.flatMapFlow`, `Flow.flatMapLatestResultFlow`
- **Parallel combinators:** `DataResult.combineAsync` and `DataResult.flatCombineAsync`
  (fail-fast first-error overloads and wait-all error-aggregating overloads)
- **Reactive combinators:** `DataResult.combineFlows` and `DataResult.flatCombineFlows`
  (2..6 flows, `Iterable`, and `vararg`)

## Choosing sibling modules

- Use **`data-result-core-coroutines`** alone if you only need `awaitAsDataResult`,
  filtering, extractions, side effects, and terminal checks.
- Add **`data-result-safe-coroutines`** for `*Catching` variants when lambdas or flow
  builders call throwing APIs.

# Package ua.railian.data.result.coroutines

Flow builders, result transformations, parallel `combineAsync`, and `combineFlows` for `DataResult<T, E>`.
