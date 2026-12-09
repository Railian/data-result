# DataResult

Typed success/failure modeling for Kotlin Multiplatform (`DataResult<T, E>`),
designed around explicit domain errors, Kotlin contracts, coroutine safety,
and modular dependencies.

## Why `DataResult`?

Unlike Kotlin's built-in `Result<T>` (which erases errors to `Throwable`),
`DataResult<T, E>` keeps both the success value `T` and the failure type `E`
in the type system:

- **Exhaustive error handling** — sealed error hierarchies are checked by the compiler.
- **Smart-cast contracts** — `isSuccess()` and `isFailure()` narrow types safely without unchecked casts.
- **Explicit exception boundaries** — pure modules (`data-result`, `data-result-coroutines`)
  never swallow exceptions; `*Catching` modules (`data-result-safe`, `data-result-safe-coroutines`)
  explicitly map exceptions via `handleException` while always rethrowing `CancellationException`.

```kotlin
sealed interface UserError {
    data object NotFound : UserError
    data class Network(val cause: Throwable) : UserError
}

val profile: DataResult<Profile, UserError> =
    DataResult.runCatching(
        block = { api.fetchProfile(userId) },
        handleException = { failure(UserError.Network(it)) },
    ).flatMap { dto ->
        dto.toProfile()?.let { success(it) } ?: failure(UserError.NotFound)
    }
```

## Choosing a module

All artifacts are published under group `io.github.railian.data`.
Pick the smallest module that matches your layer:

| Layer | Synchronous | Coroutines & Flow |
|---|---|---|
| **Foundation** (model, factories, extraction, collections / `Flow` checks) | `data-result-core` | `data-result-core-coroutines` |
| **Standard** (pure transformations, recovery, `combine*`) | `data-result` | `data-result-coroutines` |
| **Exception-safe** (`*Catching` builders, operators, `combine*Catching`) | `data-result-safe` | `data-result-safe-coroutines` |

### Dependency hierarchy

- **`data-result-core`** has **zero external dependencies** — ideal for pure domain and API contract modules.
- **`data-result`** and **`data-result-safe`** both expose `data-result-core` transitively (`api`).
- **`data-result-core-coroutines`** exposes `data-result-core` and `kotlinx-coroutines-core`.
- **`data-result-coroutines`** exposes `data-result` + `data-result-core-coroutines`.
- **`data-result-safe-coroutines`** exposes `data-result-safe` + `data-result-core-coroutines`.

> You can mix `data-result` and `data-result-safe` (or their `-coroutines` counterparts) in the same
> module whenever you want pure pipelines alongside explicit `*Catching` boundaries.
