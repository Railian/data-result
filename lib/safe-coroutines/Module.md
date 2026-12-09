# Module data-result-safe-coroutines

Exception-safe [Flow][kotlinx.coroutines.flow.Flow] builders, operators, parallel `combineAsyncCatching`, and `combineFlowsCatching` for [DataResult][ua.railian.data.result.DataResult].

## Overview

Choose `data-result-safe-coroutines` over `data-result-coroutines` when your
flow builders, flow transformations, or parallel tasks call throwing APIs
(network clients, JSON decoders, database drivers) and you want exceptions
mapped into typed `DataResult` outcomes via `handleException`.

```kotlin
val profileFlow: Flow<DataResult<Profile, ApiError>> =
    DataResult.buildFlowCatching(
        block = {
            cache.readProfile(id)?.let { emitSuccess(it) }
            emitSuccess(remoteApi.fetchProfileJson(id))
        },
        handleException = { failure(ApiError.Network(it)) },
    ).mapResultCatching(
        transform = { rawJson -> json.decodeFromString<Profile>(rawJson) },
        handleException = { failure(ApiError.InvalidPayload(it)) },
    )
```

## Exception & cancellation guarantees

- **`CancellationException` is always rethrown** — structured concurrency and
  coroutine cancellation are never swallowed.
- **Exceptions from `handleException` propagate** — mapper bugs fail loudly
  instead of being silently caught.
- **`Flow` exception transparency** — `buildFlowCatching` catches only upstream
  exceptions from `block`; downstream collector exceptions are never caught.

## What's included

- **Flow builder:** `DataResult.buildFlowCatching`
- **Flow transformations:** `mapResultCatching`, `flatMapResultCatching`,
  `mapErrorResultCatching`, `flatMapErrorResultCatching`,
  `recoverResultCatching`, `transformResultCatching`
- **Parallel combinators:** `DataResult.combineAsyncCatching` and `DataResult.flatCombineAsyncCatching`
  (fail-fast first-error overloads and wait-all error-aggregating overloads)
- **Reactive combinators:** `DataResult.combineFlowsCatching` and `DataResult.flatCombineFlowsCatching`
  (2..6 flows, `Iterable`, and `vararg`)

## Choosing sibling modules

- Use **`data-result-coroutines`** (`standard-coroutines`) when lambdas do not need exception handling.
- Use **`data-result-safe`** if you only need synchronous/inline `*Catching` APIs without coroutines.

# Package ua.railian.data.result.safe.coroutines

Exception-safe `Flow` builders, operators, parallel `combineAsyncCatching`, and `combineFlowsCatching` for `DataResult<T, E>`.
