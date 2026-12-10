---
name: library-documentation
description: >-
  Defines KDoc, Module.md, and Dokka authoring standards for the data-result KMP library.
  Use this skill whenever writing, updating, or reviewing KDoc comments, adding or editing
  root or per-module Module.md files, documenting new public APIs or overloads, or
  verifying Dokka HTML generation and Detekt doc rules.
---

# Library Documentation Guide

Consistent, intent-first KDoc and Dokka authoring standards for all six modules of `data-result`.

---

## 1. Voice & General Principles

- **Language:** Write all KDoc, `Module.md`, and Dokka content in **English**.
- **Intent-first & practical:** Lead with what the function does and *when/why* a caller should choose it in real code. Never mechanically restate the implementation or use AI filler (*"seamlessly"*, *"effortlessly"*, *"leverages"*, *"powerful"*).
- **Scannable in both IDE Quick Doc and Dokka HTML:** Keep paragraphs short (2–3 lines), guarantees crisp, and examples compact enough to read without horizontal scrolling.

---

## 2. KDoc Tiered Detail Model

Match documentation depth to the importance of the declaration — do not copy-paste boilerplate examples onto every overload.

### Tier 1 — Core types, primary operators, and 2-arg `combine*` / `flatCombine*`
1. **1-sentence summary:** Direct statement of behavior (mention `[Factory]` in scope when applicable).
2. **Practical context (1–2 sentences):** Real-world scenario or explicit contrast with the closest sibling (e.g., `map` vs `flatMap`, fail-fast vs `transformErrors`).
3. **Behavioral guarantees:** Crisp `- **Label:** ...` bullets whenever there are 2+ important contracts (Kotlin contracts, fail-fast cancellation, wait-all, `CancellationException`, exception transparency, empty-input behavior). Use a single plain sentence when there is only one guarantee.
4. **Inline Kotlin example:** Realistic, self-contained ```` ```kotlin ```` snippet (see Section 3).
5. **Cross-references:** `@see` tags (with brief distinguishing notes where useful).

### Tier 2 — Secondary operators & `Iterable` overloads
- 1-sentence summary + edge-case behavior (e.g., empty `Iterable` calls `transformValues` with an empty list) + concise guarantee bullets + `@see`.
- Include an inline example only when the usage pattern differs meaningfully from Tier 1.

### Tier 3 — Trivial factories & 3..6-arg / `vararg` combinator overloads
- 1–2 line summary + concise guarantee bullets (for concurrency/exception contracts).
- Do **not** duplicate examples already shown on the 2-arg overload.

### Terminal `Flow` operators (`any*`, `all*`, `none*`)
- Use cohesive, bullet-free prose: 1-sentence summary + 2–3 sentence real-world scenario that naturally weaves in short-circuit cancellation and empty-flow behavior (e.g., vacuous truth for `all*`/`none*`), followed by a 2–3 line domain example and `@see`.

---

## 3. Inline Kotlin Example Rules

1. **Always use inline ```` ```kotlin ```` blocks — NEVER `@sample`:**
   - IntelliJ IDEA Quick Doc / Reader Mode renders `@sample` pointing to `commonTest` as `// Unresolved`, and `commonTest` is excluded from Maven `-sources.jar`.
2. **Use realistic domain scenarios:**
   - Good: `profileApi.fetch(userId)`, `FormError.ValidationFailed(it)`, `tokenStore.isSessionExpired()`.
   - Avoid: synthetic `flowOf(DataResult.success(1))`, no-op lambdas (`transformErrors = { it }`), or `transform` examples that merely reimplement `fold`.
3. **Line width discipline:**
   - Keep code lines inside KDoc ```` ```kotlin ```` blocks **≤ 80 characters** (prevents horizontal scrolling in IDE Quick Doc popups).
   - Keep every KDoc line strictly **≤ 120 characters** (enforced by Detekt `MaxLineLength`).
   - Break long assignments cleanly after `=`:
     ```kotlin
     val dashboard: DataResult<Dashboard, ApiError> =
         DataResult.combineAsyncCatching(
             result1 = { profileApi.fetch(userId) },
             result2 = { feedApi.fetchLatest(userId) },
             transformValues = { profile, feed -> Dashboard(profile, feed) },
             handleException = { failure(ApiError.Unexpected(it)) },
         )
     ```
4. **`*Catching` argument ordering in examples:**
   - Always pass the primary lambda (`block`, `builder`, `transform`, `transformValues`) as a **named argument inside parentheses BEFORE `handleException` / `handleFinalException`** so the happy path reads before error handling:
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

---

## 4. `Module.md` & Dokka Landing Page Standards

### Root `Module.md` (included by root `build.gradle.kts`)
- Included via `dokka { dokkaPublications.html { includes.from("Module.md") } }`.
- Start with `# DataResult` (plain Markdown heading — Dokka renders `# Module ...` literally in root publication `includes`).
- Do **not** use KDoc `[Symbol][fqn]` links in root `Module.md` (the root project has no Kotlin source set).
- Owns the library overview, `kotlin.Result` comparison, **2×3 module selection matrix**, and transitive dependency hierarchy.

### Per-module `lib/<module>/Module.md` (auto-included by `PublishingConfigs.kt`)
- First heading MUST be `# Module <resolvedArtifactId>` matching `moduleName` in `PublishingConfigs.kt`:
  - `data-result-core` (`lib/core`)
  - `data-result-core-coroutines` (`lib/core-coroutines`)
  - `data-result` (`lib/standard`)
  - `data-result-coroutines` (`lib/standard-coroutines`)
  - `data-result-safe` (`lib/safe`)
  - `data-result-safe-coroutines` (`lib/safe-coroutines`)
- **Opening 1-sentence summary:** use plain backticks (`` `DataResult` ``, `` `Flow` ``) instead of `[Label][fqn]` links — Dokka flattens KDoc links in the first paragraph to raw FQNs in the root `All modules:` table.
- **Required section structure** (do **not** repeat the 2×3 module matrix here — it lives in root `Module.md`):
  1. `## When to use this module` — exact Maven artifact (`io.github.railian.data:<artifact-id>`) and transitive `api` dependencies. **Never hardcode library version numbers** in `Module.md` (versions are managed only in `gradle.properties` and `README.md`).
  2. `## Key patterns` — 2–3 short, real-world recipes highlighting this module's primary capabilities.
  3. `## API quick reference` — Markdown table (`| Goal | API |`) with **clickable fully-qualified Dokka links** (e.g., `[map][ua.railian.data.result.map]`).
  4. `## Contracts & guarantees` — 3–4 crisp module-specific technical guarantees.
  5. `# Package <package.name>` — concise 1–2 sentence package description (not a verbatim repeat of the module title).

---

## 5. Dokka & Detekt Gotchas

- **Strict Dokka (`failOnWarning = true`):**
  - Every `[Symbol]` link must resolve in file scope or use a fully qualified target (e.g., `[CancellationException][kotlin.coroutines.cancellation.CancellationException]`).
  - Never link to type parameters absent on that declaration — use backticks (e.g., `` `E` `` / `` `T` `` on `success` and `failure`).
  - Respect module dependency boundaries: `lib/safe` depends on `lib/core`, **not** `lib/standard` (never link from `safe` to `standard` symbols).
  - In Markdown table headers, avoid inline backticks immediately after `&` (Dokka strips the space, rendering `&Flow` — write `Coroutines & Flow`).
- **Detekt (`allRules = true`):**
  - Enforces `MaxLineLength` (120 chars) inside KDoc comments.
  - Removing a KDoc `[symbol]` link can leave an import unused (`UnusedImports`, e.g., `kotlinx.coroutines.coroutineScope`).
- **Syncing `Module.md` with API changes:**
  - Whenever adding, renaming, or removing public functions/types, update the corresponding module's `API quick reference` table in `lib/<module>/Module.md`.

---

## 6. Verification & Local Preview

Run the full quality gate after documentation edits:

```bash
./gradlew detekt compileCommonMainKotlinMetadata jvmTest checkKotlinAbi dokkaGeneratePublicationHtml
```

Optional check to ensure all `.kt` inline examples stay ≤ 80 chars:

```bash
python3 -c '
import glob, re
for path in sorted(glob.glob("lib/*/src/commonMain/**/*.kt", recursive=True)):
    in_code = False
    for idx, line in enumerate(open(path).read().splitlines(), 1):
        clean = re.sub(r"^\s*\*\s?", "", line)
        if clean.startswith("```kotlin"): in_code = True; continue
        if clean.startswith("```"): in_code = False; continue
        if in_code and len(clean) > 80: print(f"{path}:{idx} ({len(clean)}): {clean}")
'
```

Preview the aggregated multi-module Dokka site locally (avoids IntelliJ's `localhost:63342/data-result/...` module-name ambiguity and browser `file://` CORS blocking `navigation.html`):

```bash
python3 -m http.server --directory build/dokka/html 8080
# Open http://localhost:8080
```
