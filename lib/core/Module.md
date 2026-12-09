# Module data-result-core

Core types and foundational operations for typed success/failure handling with [DataResult][ua.railian.data.result.DataResult].

## Overview

`data-result-core` is the minimal, zero-dependency foundation of the library.
Use it when you only need the `DataResult<T, E>` model and basic operations
(for example, in domain or API modules) without pulling in transformation
pipelines, exception-catching helpers, or coroutines.

```kotlin
sealed interface UserError {
    data object NotFound : UserError
    data class InvalidId(val raw: String) : UserError
}

fun findUser(rawId: String): DataResult<String, UserError> {
    val id = rawId.toIntOrNull() ?: return DataResult.failure(UserError.InvalidId(rawId))
    return if (id == 1) DataResult.success("Alice") else DataResult.failure(UserError.NotFound)
}
```

## What's included

- **Core type:** [DataResult][ua.railian.data.result.DataResult] with
  [Success][ua.railian.data.result.DataResult.Success],
  [Failure][ua.railian.data.result.DataResult.Failure], and
  [Factory][ua.railian.data.result.DataResult.Factory]
- **Factories & interop:** `success`, `failure`, `typedSuccess`, `typedFailure`, `Result.toDataResult`
- **Smart-cast checks:** `isSuccess`, `isFailure` (with Kotlin contracts)
- **Extraction & folding:** `getOrNull`, `errorOrNull`, `getOrDefault`, `getOrElse`, `fold`, `flatten`
- **Side effects:** `onSuccess`, `onFailure`
- **Collection helpers:** `filterIsSuccess`, `filterIsFailure`, `values`, `errors`

## Choosing sibling modules

- Add **`data-result`** (`standard`) for `map`, `flatMap`, `recover`, `build`, and `combine`.
- Add **`data-result-safe`** for `*Catching` variants that map thrown exceptions via `handleException`.
- Add **`data-result-core-coroutines`**, **`data-result-coroutines`**, or **`data-result-safe-coroutines`**
  for `Flow` and `Deferred` extensions.

# Package ua.railian.data.result

Core `DataResult<T, E>` model, factories, extractions, side effects, and collection utilities.
