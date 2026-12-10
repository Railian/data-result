# Module data-result-coroutines

Standard `Flow` builders, result operators, parallel `combineAsync`,
and reactive `combineFlows` for `DataResult`.

## When to use this module

Add `io.github.railian.data:data-result-coroutines` (exposes `data-result` and
`data-result-core-coroutines` transitively) when transforming `Flow<DataResult<T, E>>`
streams, switching between flows on success, or combining concurrent `suspend` calls and
reactive flows whose lambdas do not need exception catching.

## Key patterns

### Building and transforming a result `Flow`

```kotlin
val userNames: Flow<DataResult<String, ApiError>> =
    DataResult.buildFlow {
        cache.readUser(id)?.let { emitSuccess(it) }
        emit(remoteApi.fetchUser(id))
    }.mapResult { user -> user.displayName }
```

### Running independent calls in parallel (`combineAsync`)

```kotlin
val dashboard: DataResult<Dashboard, ApiError> =
    DataResult.combineAsync(
        result1 = { profileRepo.fetch(userId) },
        result2 = { feedRepo.fetchLatest(userId) },
    ) { profile, feed -> Dashboard(profile, feed) }
```

### Merging reactive streams with full error aggregation (`combineFlows`)

```kotlin
val formFlow: Flow<DataResult<Credentials, FormError>> =
    DataResult.combineFlows(
        flow1 = emailValidationFlow,    // FieldError.InvalidEmail
        flow2 = passwordValidationFlow, // FieldError.WeakPassword
        transformErrors = { FormError.ValidationFailed(it) },
    ) { email, password -> Credentials(email, password) }
```

## API quick reference

| Goal | API |
|---|---|
| Emit typed results from a cold `Flow` builder | [buildFlow][ua.railian.data.result.coroutines.buildFlow] |
| Transform `Success` values in a `Flow` | [mapResult][ua.railian.data.result.coroutines.mapResult], [flatMapResult][ua.railian.data.result.coroutines.flatMapResult] |
| Translate or recover `Failure` errors in a `Flow` | [mapErrorResult][ua.railian.data.result.coroutines.mapErrorResult], [flatMapErrorResult][ua.railian.data.result.coroutines.flatMapErrorResult], [recoverResult][ua.railian.data.result.coroutines.recoverResult] |
| Inspect or override each `DataResult` emission | [transformResult][ua.railian.data.result.coroutines.transformResult] |
| Switch into a `Flow` from a `DataResult` or latest emission (`@ExperimentalDataResultApi`) | [flatMapToFlow][ua.railian.data.result.coroutines.flatMapToFlow], [flatMapLatestResultFlow][ua.railian.data.result.coroutines.flatMapLatestResultFlow] |
| Run 2..6 / `Iterable` / `vararg` tasks concurrently | [combineAsync][ua.railian.data.result.coroutines.combineAsync], [flatCombineAsync][ua.railian.data.result.coroutines.flatCombineAsync] |
| Combine latest emissions of 2..6 / `Iterable` / `vararg` flows | [combineFlows][ua.railian.data.result.coroutines.combineFlows], [flatCombineFlows][ua.railian.data.result.coroutines.flatCombineFlows] |

## Contracts & guarantees

- **Fail-fast vs wait-all in `combineAsync`** — overloads without `transformErrors` cancel
  sibling coroutines immediately on the first `Failure`; overloads with `transformErrors`
  wait for every branch to finish so all typed failures can be aggregated in argument order.
- **No exception swallowing** — exceptions thrown by any branch, builder, or lambda cancel
  siblings (in structured concurrency) and propagate normally. Use `data-result-safe-coroutines`
  when exceptions should be mapped via `handleException`.
- **Reactive re-evaluation in `combineFlows`** — recomputes whenever any upstream flow emits,
  waiting until every input flow has produced at least one value.

# Package ua.railian.data.result.coroutines

Pure coroutine and [Flow][kotlinx.coroutines.flow.Flow] builders, result transformations,
flow switching, parallel `combineAsync`, and reactive `combineFlows` for
[DataResult][ua.railian.data.result.DataResult].
