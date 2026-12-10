# Module data-result

Standard pure transformations, recovery helpers, and combinators for `DataResult`.

## When to use this module

Add `io.github.railian.data:data-result` (exposes `data-result-core` transitively) as the
default day-to-day module for composing typed error-handling pipelines where lambdas do not
throw. For code that calls throwing APIs (network, JSON parsing, file I/O), pair or replace
it with `data-result-safe`.

## Key patterns

### Chaining dependent steps & translating layer errors

```kotlin
val receipt: DataResult<Receipt, CheckoutError> =
    loadCart(cartId)
        .flatMap { cart -> chargeCard(cart.total) }
        .map { payment -> Receipt(payment.id, payment.amount) }
        .mapError { CheckoutError.PaymentFailed(it) }
```

### Falling back on failure

```kotlin
val profile: DataResult<Profile, AppError> =
    remoteSource.fetchProfile(id)
        .flatMapError { localCache.readProfile(id) }
```

### Combining results (fail-fast vs collect all errors)

```kotlin
val credentials: DataResult<Credentials, FormError> =
    DataResult.combine(
        result1 = validateEmail(email),       // FieldError.InvalidEmail
        result2 = validatePassword(password), // FieldError.WeakPassword
        transformErrors = { FormError.ValidationFailed(it) },
    ) { validEmail, validPassword ->
        Credentials(validEmail, validPassword)
    }
```

## API quick reference

| Goal | API |
|---|---|
| Build a result with `Factory` in scope | [build][ua.railian.data.result.build] |
| Transform a `Success` value | [map][ua.railian.data.result.map], [flatMap][ua.railian.data.result.flatMap] |
| Translate or recover from a `Failure` | [mapError][ua.railian.data.result.mapError], [flatMapError][ua.railian.data.result.flatMapError], [recover][ua.railian.data.result.recover] |
| Inspect or override the entire `DataResult` | [transform][ua.railian.data.result.transform] |
| Combine 2..6 / `Iterable` / `vararg` (first error) | [combine][ua.railian.data.result.combine], [flatCombine][ua.railian.data.result.flatCombine] |
| Combine 2..6 / `Iterable` / `vararg` (aggregate all errors) | [combine][ua.railian.data.result.combine], [flatCombine][ua.railian.data.result.flatCombine] (`transformErrors`) |

## Contracts & guarantees

- **No exception swallowing** — lambdas are treated as pure; any thrown exception propagates
  normally rather than being silently caught.
- **Zero-overhead `inline` operators** — every function in this module is `inline` with
  Kotlin `callsInPlace` contracts, enabling non-local returns and zero lambda allocation.
- **Predictable error ordering** — first-error `combine` overloads return the first
  `Failure` in argument/iteration order; `transformErrors` overloads pass all collected
  errors in that same order.
- **Empty collection behavior** — `combine(emptyList())` succeeds and invokes
  `transformValues` with an empty list.

# Package ua.railian.data.result

Pure `inline` builders, value and error transformations, recovery helpers, and
first-error / error-aggregating combinators for [DataResult][ua.railian.data.result.DataResult].
