# Module data-result-safe

Exception-safe builders, transformations, and combinators for `DataResult`.

## When to use this module

Add `io.github.railian.data:data-result-safe` (exposes `data-result-core` transitively) at
boundaries with throwing APIs — HTTP clients, JSON decoders, database drivers, file I/O, or
third-party SDKs — whenever exceptions should be caught and mapped into typed
[DataResult][ua.railian.data.result.DataResult] outcomes via `handleException`.

## Key patterns

### Wrapping throwing boundaries & decoding safely

```kotlin
val user: DataResult<User, ApiError> =
    DataResult.runCatching(
        block = { api.fetchUserJson(id) },
        handleException = { failure(ApiError.Network(it)) },
    ).mapCatching(
        transform = { rawJson -> json.decodeFromString<User>(rawJson) },
        handleException = { failure(ApiError.InvalidPayload(it)) },
    )
```

### Retrying transient throwing calls

```kotlin
val token: DataResult<Token, ApiError> =
    DataResult.runCatching(
        retryAttempts = 2,
        block = { attempt ->
            logger.debug("Token fetch attempt #$attempt")
            authApi.requestToken()
        },
        handleFinalException = { failure(ApiError.Unreachable(it)) },
    )
```

### Combining results with a throwing combiner

```kotlin
val payload: DataResult<String, CryptoError> =
    DataResult.combineCatching(
        result1 = secretKeyResult,
        result2 = ciphertextResult,
        transformValues = { key, cipher -> decrypt(key, cipher) },
        handleException = { failure(CryptoError.DecryptionFailed(it)) },
    )
```

## API quick reference

| Goal | API |
|---|---|
| Wrap a throwing call (single-shot or with retries) | [runCatching][ua.railian.data.result.safe.runCatching] |
| Mix explicit `success`/`failure` with throwing code | [buildCatching][ua.railian.data.result.safe.buildCatching] |
| Transform a `Success` value with a throwing lambda | [mapCatching][ua.railian.data.result.safe.mapCatching], [flatMapCatching][ua.railian.data.result.safe.flatMapCatching] |
| Translate or recover from `Failure` with a throwing lambda | [mapErrorCatching][ua.railian.data.result.safe.mapErrorCatching], [flatMapErrorCatching][ua.railian.data.result.safe.flatMapErrorCatching], [recoverCatching][ua.railian.data.result.safe.recoverCatching] |
| Inspect or override the whole `DataResult` safely | [transformCatching][ua.railian.data.result.safe.transformCatching] |
| Combine 2..6 / `Iterable` / `vararg` (first error or `transformErrors`) | [combineCatching][ua.railian.data.result.safe.combineCatching], [flatCombineCatching][ua.railian.data.result.safe.flatCombineCatching] |

## Contracts & guarantees

- **`CancellationException` is always rethrown** — [CancellationException][kotlin.coroutines.cancellation.CancellationException]
  bypasses `handleException` (and aborts retries immediately) so structured concurrency is never broken.
- **Exceptions from `handleException` propagate** — bugs inside your error mapper fail loudly
  instead of being silently swallowed.
- **`Factory` in `handleException` scope** — your handler can return `failure(...)` or recover
  into `success(...)` when appropriate.
- **Inline with `callsInPlace` contracts** — supports `suspend` calls inside lambdas without
  extra wrapper functions.

# Package ua.railian.data.result.safe

Cancellation-safe `*Catching` builders (including retries), value/error transformations,
recovery helpers, and combinators for [DataResult][ua.railian.data.result.DataResult].
