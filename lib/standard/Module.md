# Module data-result

Standard transformation, recovery, and combination operators for [DataResult][ua.railian.data.result.DataResult].

## Overview

`data-result` is the main day-to-day module for building typed error-handling
pipelines on top of `data-result-core`. Lambdas in this module are pure and do
not swallow exceptions — any thrown exception propagates normally.

```kotlin
val receipt: DataResult<Receipt, CheckoutError> =
    loadCart(cartId)
        .flatMap { cart -> chargeCard(cart.total) }
        .map { payment -> Receipt(payment.id, payment.amount) }
        .mapError { CheckoutError.PaymentFailed(it) }
```

## What's included

- **Builder:** `DataResult.build`
- **Value transformations:** `map`, `flatMap`
- **Error transformations & recovery:** `mapError`, `flatMapError`, `recover`, `transform`
- **Combinators:** `DataResult.combine` and `DataResult.flatCombine`
  (2..6 arguments, `Iterable`, and `vararg`; both first-error and error-aggregating overloads)

## Choosing sibling modules

- Use **`data-result-core`** alone if a module only needs `DataResult`, factories, and extraction.
- Add **`data-result-safe`** for `*Catching` variants when lambdas call throwing APIs.
- Add **`data-result-coroutines`** for `Flow` operators (`mapResult`, `flatMapResult`, `buildFlow`),
  parallel `combineAsync`, and `combineFlows`.

# Package ua.railian.data.result

Builders, transformations, recovery helpers, and combinators for `DataResult<T, E>`.
