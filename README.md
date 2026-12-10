# data-result

[![Maven Central](https://img.shields.io/maven-central/v/io.github.railian.data/data-result?label=Maven%20Central)](https://central.sonatype.com/artifact/io.github.railian.data/data-result)
[![Build & Check](https://github.com/Railian/data-result/actions/workflows/build-and-check.yml/badge.svg)](https://github.com/Railian/data-result/actions/workflows/build-and-check.yml)
[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)

A Kotlin Multiplatform alternative to Kotlin's `Result` that lets you use **your own error type `E`** instead of `Throwable`.

- **Typed errors:** model failures with sealed classes/interfaces and handle them with `when`.
- **Pick only what you need:** add coroutines or exception-catching (`*Catching`) operators only if you use them.
- **No extra dependencies:** the non-coroutines modules depend only on Kotlin stdlib.

---

## Modules

Pick from **4 artifacts** based on two choices: whether you use **Coroutines**, and whether you want **standard** operators, **`*Catching` (safe)** operators, or **both**.

| Artifact | Use when | What's inside |
|---|---|---|
| `data-result` | Standard style, no coroutines | `DataResult`, collections & `Sequence`, `map`, `flatMap`, `mapError`, `recover`, `combine` |
| `data-result-coroutines` | Standard style + Coroutines & `Flow` | Everything in `data-result` + `Flow` helpers, `mapResult`, `combineAsync`, `combineFlows` |
| `data-result-safe` | `*Catching` only, no coroutines | `DataResult`, collections & `Sequence`, `runCatching`, `mapCatching`, `flatMapCatching`, `mapErrorCatching`, `recoverCatching`, `combineCatching` |
| `data-result-safe-coroutines` | `*Catching` only + Coroutines & `Flow` | Everything in `data-result-safe` + `Flow` helpers, `buildFlowCatching`, `mapResultCatching`, `combineAsyncCatching`, `combineFlowsCatching` |

**How to choose:**
- **Standard only:** add `data-result` (or `data-result-coroutines` if you use `Flow`).
- **Safe (`*Catching`) only:** add `data-result-safe` (or `data-result-safe-coroutines`). Standard `map`, `combine`, `combineAsync`, and `combineFlows` won't appear in autocomplete.
- **Both together:** add `data-result` + `data-result-safe` (or `data-result-coroutines` + `data-result-safe-coroutines`). They share the same `DataResult` type with no conflicts.

<details>
<summary>Core foundation artifacts (added automatically)</summary>

`data-result-core` and `data-result-core-coroutines` hold the shared `DataResult` and `Flow` utilities and are pulled in automatically by the modules above. You only need them directly if you want a minimal API module without any transformation operators.

</details>

---

## Installation

Add `mavenCentral()` to your repositories, then include the artifact(s) you need.

### Kotlin Multiplatform

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // Standard (pick one)
            implementation("io.github.railian.data:data-result:0.3.0")
            implementation("io.github.railian.data:data-result-coroutines:0.3.0")

            // Safe / *Catching (pick one, or combine with Standard above)
            implementation("io.github.railian.data:data-result-safe:0.3.0")
            implementation("io.github.railian.data:data-result-safe-coroutines:0.3.0")
        }
    }
}
```

### Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
data-result = "0.3.0"

[libraries]
data-result = { module = "io.github.railian.data:data-result", version.ref = "data-result" }
data-result-coroutines = { module = "io.github.railian.data:data-result-coroutines", version.ref = "data-result" }
data-result-safe = { module = "io.github.railian.data:data-result-safe", version.ref = "data-result" }
data-result-safe-coroutines = { module = "io.github.railian.data:data-result-safe-coroutines", version.ref = "data-result" }
```

### JVM / Android

```kotlin
dependencies {
    implementation("io.github.railian.data:data-result:0.3.0")
}
```

### Maven (JVM)

```xml
<dependency>
    <groupId>io.github.railian.data</groupId>
    <artifactId>data-result-jvm</artifactId>
    <version>0.3.0</version>
</dependency>
```

---

## Quick Start

### 1. Creating and handling results

```kotlin
import ua.railian.data.result.*

sealed interface UserError {
    data object NotFound : UserError
    data class Network(val cause: Throwable) : UserError
}

data class User(val id: String, val name: String)

fun findUser(id: String): DataResult<User, UserError> {
    if (id.isBlank()) return DataResult.failure(UserError.NotFound)
    return DataResult.success(User(id, "Alice"))
}

val displayName: String = findUser("42")
    .onSuccess { println("Loaded ${it.name}") }
    .onFailure { println("Error: $it") }
    .fold(
        onSuccess = { it.name },
        onFailure = { "Guest" },
    )
```

### 2. Transforming & combining (`data-result`)

```kotlin
import ua.railian.data.result.*

val greeting: DataResult<String, UserError> = findUser("42")
    .map { user -> "Hello, ${user.name}!" }

// Fail on first error (supports 2..6 results, Iterable, or vararg)
val combined = DataResult.combine(
    result1 = findUser("1"),
    result2 = findUser("2"),
) { u1, u2 -> "${u1.name} & ${u2.name}" }

// Or accumulate all errors
val allErrors = DataResult.combine(
    result1 = findUser(""),
    result2 = findUser(""),
    transformErrors = { errors -> errors.joinToString() },
) { u1, u2 -> "${u1.name} & ${u2.name}" }
```

### 3. Coroutines & `Flow` (`data-result-coroutines` / `data-result-safe-coroutines`)

Build reactive repository streams and combine them directly into UI state in a ViewModel:

```kotlin
import kotlinx.coroutines.flow.Flow
import ua.railian.data.result.DataResult
import ua.railian.data.result.coroutines.*

// Repository: emit cached user immediately, then refresh from network
fun observeUser(id: String): Flow<DataResult<User, UserError>> = DataResult.buildFlow {
    localCache.findUser(id)?.let { emitSuccess(it) }
    emit(fetchUser(id))
}

// ViewModel: combine independent result flows and map straight to UI state
val profileUiState: Flow<ProfileUiState> = DataResult.combineFlows(
    flow1 = observeUser(userId),
    flow2 = observeNotificationsCount(userId),
) { user, unreadCount ->
    Profile(user, unreadCount)
}
    .onEachFailure { error -> logger.warn("Profile error: $error") }
    .foldResult(
        onSuccess = { profile -> ProfileUiState.Content(profile) },
        onFailure = { error -> ProfileUiState.Error(error) },
    )

// Run independent suspend calls in parallel (cancels siblings on first failure)
suspend fun loadProfile(userId: String): DataResult<Profile, UserError> =
    DataResult.combineAsync(
        result1 = { fetchUser(userId) },
        result2 = { fetchNotificationsCount(userId) },
    ) { user, unreadCount ->
        Profile(user, unreadCount)
    }
```

*(With `data-result-safe-coroutines`, use `buildFlowCatching`, `mapResultCatching`, `flatMapResultCatching`, `combineAsyncCatching`, and `combineFlowsCatching` whenever your lambdas may throw.)*

### 4. Exception-safe operations (`data-result-safe`)

Wrap throwing data-layer calls (network, parsing, storage) and turn exceptions into typed domain errors:

```kotlin
import ua.railian.data.result.*
import ua.railian.data.result.safe.*

suspend fun fetchUser(id: String): DataResult<User, UserError> =
    DataResult.buildCatching(
        handleException = { failure(UserError.Network(it)) },
    ) {
        val user = api.fetchUser(id) ?: return@buildCatching failure(UserError.NotFound)
        success(user)
    }.flatMapErrorCatching(
        handleException = { failure(UserError.Network(it)) },
    ) { error ->
        when (error) {
            // Fall back to local cache on network failure, but keep NotFound as-is
            is UserError.Network -> localCache.findUser(id)?.let { success(it) } ?: failure(error)
            UserError.NotFound -> failure(error)
        }
    }
```

---

## API Documentation

Full multi-module Dokka API documentation is published to GitHub Pages:
[https://railian.github.io/data-result/](https://railian.github.io/data-result/)

---

## License

```text
Copyright 2024 Yevhen Railian

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
