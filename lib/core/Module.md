# Module data-result-core

Zero-dependency foundation providing `DataResult`,
factories, smart-cast checks, extraction helpers, side effects, and collection utilities.

## When to use this module

Add `io.github.railian.data:data-result-core` (zero external dependencies) when a module
only needs the [DataResult][ua.railian.data.result.DataResult] contract — for example,
shared domain models, repository interfaces, or lightweight API modules that should not
pull in transformation pipelines, exception-catching helpers, or coroutines.

## Key patterns

### Modeling typed outcomes

```kotlin
sealed interface UserError {
    data object NotFound : UserError
    data class InvalidId(val raw: String) : UserError
}

fun findUser(rawId: String): DataResult<String, UserError> {
    val id = rawId.toIntOrNull()
        ?: return DataResult.failure(UserError.InvalidId(rawId))
    return if (id == 1) {
        DataResult.success("Alice")
    } else {
        DataResult.failure(UserError.NotFound)
    }
}
```

### Handling outcomes with smart casts or `fold`

```kotlin
val result: DataResult<String, UserError> = findUser(input)

val label: String = result.fold(
    onSuccess = { name -> "Hello, $name" },
    onFailure = { error -> "Error: $error" },
)

if (result.isSuccess()) {
    // smart-cast to DataResult.Success<String, UserError>
    println(result.value)
}
```

### Splitting batches of results

```kotlin
val results: List<DataResult<Order, OrderError>> = loadOrders(ids)
val loaded: List<Order> = results.values()
val failed: List<OrderError> = results.errors()
```

## API quick reference

| Goal | API |
|---|---|
| Core sealed hierarchy & factory scope | [DataResult][ua.railian.data.result.DataResult], [Success][ua.railian.data.result.DataResult.Success], [Failure][ua.railian.data.result.DataResult.Failure], [Factory][ua.railian.data.result.DataResult.Factory] |
| Create results (inferred or explicit types) | [success][ua.railian.data.result.success], [failure][ua.railian.data.result.failure], [typedSuccess][ua.railian.data.result.typedSuccess], [typedFailure][ua.railian.data.result.typedFailure] |
| Convert Kotlin `Result<T>` | [toDataResult][ua.railian.data.result.toDataResult] |
| Smart-cast type checks | [isSuccess][ua.railian.data.result.isSuccess], [isFailure][ua.railian.data.result.isFailure] |
| Extract values or errors | [getOrNull][ua.railian.data.result.getOrNull], [errorOrNull][ua.railian.data.result.errorOrNull], [getOrDefault][ua.railian.data.result.getOrDefault], [getOrElse][ua.railian.data.result.getOrElse] |
| Collapse both branches / unwrap nesting | [fold][ua.railian.data.result.fold], [flatten][ua.railian.data.result.flatten] |
| Observe side effects without changing the result | [onSuccess][ua.railian.data.result.onSuccess], [onFailure][ua.railian.data.result.onFailure] |
| Filter or unpack `Iterable` / `Sequence` batches | [filterIsSuccess][ua.railian.data.result.filterIsSuccess], [filterIsFailure][ua.railian.data.result.filterIsFailure], [values][ua.railian.data.result.values], [errors][ua.railian.data.result.errors] |
| Experimental API opt-in marker | [ExperimentalDataResultApi][ua.railian.data.result.ExperimentalDataResultApi] |

## Contracts & guarantees

- **Zero dependencies** — depends only on the Kotlin standard library across all KMP targets.
- **Smart-cast contracts** — [isSuccess][ua.railian.data.result.isSuccess] and
  [isFailure][ua.railian.data.result.isFailure] declare Kotlin contracts so `result.value`
  and `result.error` are directly accessible in narrowed branches.
- **Inline lambdas with `callsInPlace`** — [fold][ua.railian.data.result.fold],
  [getOrElse][ua.railian.data.result.getOrElse], [onSuccess][ua.railian.data.result.onSuccess],
  and [onFailure][ua.railian.data.result.onFailure] support non-local returns and
  definite-assignment analysis.
- **Covariant types** — `DataResult<out T, out E>` allows widening values and errors naturally
  (e.g., returning `DataResult.success(x)` where `DataResult<X, AnyError>` is expected).

# Package ua.railian.data.result

Core [DataResult][ua.railian.data.result.DataResult] sealed model, factory functions,
Kotlin-contract type checks, extraction/folding helpers, side effects, and `Iterable`/`Sequence`
utilities.
