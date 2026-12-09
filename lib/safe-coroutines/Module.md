# Module data-result-safe-coroutines

Exception-safe `Flow` builders, result operators, parallel `combineAsyncCatching`,
and reactive `combineFlowsCatching` for `DataResult`.

## When to use this module

Add `io.github.railian.data:data-result-safe-coroutines` (exposes `data-result-safe` and
`data-result-core-coroutines` transitively) when flow builders, flow transformations,
parallel tasks, or reactive combinators call throwing APIs and should map exceptions into
typed [DataResult][ua.railian.data.result.DataResult] outcomes via `handleException`.

## Key patterns

### Exception-safe cache-then-network `Flow`

```kotlin
val profileFlow: Flow<DataResult<Profile, ApiError>> =
    DataResult.buildFlowCatching(
        block = {
            cache.readProfile(id)?.let { emitSuccess(it) }
            emitSuccess(remoteApi.fetchProfileJson(id))
        },
        handleException = { failure(ApiError.Network(it)) },
    ).mapResultCatching(
        transform = { json.decodeFromString<Profile>(it) },
        handleException = { failure(ApiError.InvalidPayload(it)) },
    )
```

### Parallel fail-fast calls with exception mapping

```kotlin
val dashboard: DataResult<Dashboard, ApiError> =
    DataResult.combineAsyncCatching(
        result1 = { profileApi.fetch(userId) },
        result2 = { feedApi.fetchLatest(userId) },
        transformValues = { profile, feed -> Dashboard(profile, feed) },
        handleException = { failure(ApiError.Unexpected(it)) },
    )
```

### Combining reactive flows when parsing or decoding may throw

```kotlin
val scheduleFlow: Flow<DataResult<Schedule, ScheduleError>> =
    DataResult.combineFlowsCatching(
        flow1 = dateFlow,     // InputError.InvalidDate
        flow2 = timezoneFlow, // InputError.InvalidZone
        transformValues = { date, zone -> parseSchedule(date, zone) },
        transformErrors = { ScheduleError.InvalidInputs(it) },
        handleException = { failure(ScheduleError.ParseFailed(it)) },
    )
```

## API quick reference

| Goal | API |
|---|---|
| Emit typed results from a throwing `Flow` builder | [buildFlowCatching][ua.railian.data.result.safe.coroutines.buildFlowCatching] |
| Transform `Success` emissions safely | [mapResultCatching][ua.railian.data.result.safe.coroutines.mapResultCatching], [flatMapResultCatching][ua.railian.data.result.safe.coroutines.flatMapResultCatching] |
| Translate or recover `Failure` emissions safely | [mapErrorResultCatching][ua.railian.data.result.safe.coroutines.mapErrorResultCatching], [flatMapErrorResultCatching][ua.railian.data.result.safe.coroutines.flatMapErrorResultCatching], [recoverResultCatching][ua.railian.data.result.safe.coroutines.recoverResultCatching] |
| Inspect or override each emission safely | [transformResultCatching][ua.railian.data.result.safe.coroutines.transformResultCatching] |
| Run 2..6 / `Iterable` / `vararg` tasks concurrently & safely | [combineAsyncCatching][ua.railian.data.result.safe.coroutines.combineAsyncCatching], [flatCombineAsyncCatching][ua.railian.data.result.safe.coroutines.flatCombineAsyncCatching] |
| Combine latest emissions of 2..6 / `Iterable` / `vararg` flows safely | [combineFlowsCatching][ua.railian.data.result.safe.coroutines.combineFlowsCatching], [flatCombineFlowsCatching][ua.railian.data.result.safe.coroutines.flatCombineFlowsCatching] |

## Contracts & guarantees

- **`CancellationException` is always rethrown** — structured concurrency and coroutine
  cancellation are never swallowed or routed to `handleException`.
- **Exceptions from `handleException` propagate** — mapper bugs fail loudly instead of being
  silently caught.
- **`Flow` exception transparency** — [buildFlowCatching][ua.railian.data.result.safe.coroutines.buildFlowCatching]
  catches only upstream exceptions thrown by `block`; downstream collector exceptions always propagate.
- **Fail-fast vs wait-all in `combineAsyncCatching`** — first-error overloads cancel siblings on
  the first `Failure`; `transformErrors` overloads wait for all typed failures, while any thrown
  exception cancels siblings and is mapped via `handleException`.

# Package ua.railian.data.result.safe.coroutines

Cancellation-safe `*Catching` [Flow][kotlinx.coroutines.flow.Flow] builders, stream operators,
parallel `combineAsyncCatching`, and reactive `combineFlowsCatching` for
[DataResult][ua.railian.data.result.DataResult].
