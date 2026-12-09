# Module data-result-safe

Exception-safe builders, transformations, and combinators for [DataResult][ua.railian.data.result.DataResult].

## Overview

Choose `data-result-safe` over `data-result` when your lambdas call code that may
throw (network clients, JSON parsers, file I/O, third-party SDKs) and you want
caught exceptions mapped into typed `DataResult` outcomes via `handleException`.

```kotlin
val user: DataResult<User, ApiError> = DataResult
    .runCatching(
        block = { api.fetchUserJson(id) },
        handleException = { failure(ApiError.Network(it)) },
    )
    .mapCatching(
        transform = { rawJson -> json.decodeFromString<User>(rawJson) },
        handleException = { failure(ApiError.InvalidPayload(it)) },
    )
```

## Exception & cancellation guarantees

Every `*Catching` API in this module follows two strict rules:

- **`CancellationException` is always rethrown** — structured concurrency and
  coroutine cancellation are never swallowed.
- **Exceptions from `handleException` propagate** — mapper errors fail loudly
  instead of being silently caught.

## What's included

- **Builders:** `DataResult.runCatching` (single-shot and retryable overloads), `DataResult.buildCatching`
- **Value transformations:** `mapCatching`, `flatMapCatching`
- **Error transformations & recovery:** `mapErrorCatching`, `flatMapErrorCatching`,
  `recoverCatching`, `transformCatching`
- **Combinators:** `DataResult.combineCatching` and `DataResult.flatCombineCatching`
  (2..6 arguments, `Iterable`, and `vararg`; both first-error and error-aggregating overloads)

## Choosing sibling modules

- Use **`data-result`** (`standard`) when lambdas are pure and do not need exception handling.
- Add **`data-result-safe-coroutines`** for `*Catching` flow builders, flow operators,
  `combineAsyncCatching`, and `combineFlowsCatching`.

# Package ua.railian.data.result.safe

Exception-safe builders, operators, and combinators for `DataResult<T, E>`.
