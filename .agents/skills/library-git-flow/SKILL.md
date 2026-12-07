---
name: library-git-flow
description: >-
  Defines the Git Flow, agent approval gates, commit/PR authoring standards, and release
  lifecycle for the KMP library. Use this skill whenever creating feature/fix branches,
  writing commit messages or PR descriptions, pushing branches, opening or merging PRs,
  handling hotfixes/maintenance branches, bumping library versions, updating README.md
  for a new version, or publishing a release to Maven Central.
---

# Library Git Flow

Trunk-Based / GitHub Flow workflow for developing, versioning, and releasing.

---

## 0. Agent Approval Policy (Mandatory Gate)

When an AI agent operates with Git or GitHub CLI (`gh`) access in this repository, the following rules are **strictly mandatory** (and mechanically enforced via `.agents/hooks.json` / `.agents/hooks/git-guard.py` using `PreToolUse` `force_ask`, plus always-on reminders in `AGENTS.md`):

1. **Never perform Git or GitHub write operations without explicit user confirmation** for that specific action:
   - `git commit` (including `--amend`)
   - `git push` (including `--force-with-lease`)
   - `gh pr create`, `gh pr edit`, `gh pr merge`, `gh pr close`
   - `gh release create`, `git tag`
   - History-rewriting or branch-modifying commands (`git rebase`, `git merge`, `git reset`, deleting local/remote branches)
2. **Read-only inspection is allowed freely** without prior confirmation:
   - `git status`, `git diff`, `git log`, `git branch`, `gh auth status`, `gh label list`, `gh pr checks`, `gh pr view`, `./gradlew ...`
3. **Always present a complete preview before requesting approval:**
   - **Exact operation & target** (source branch, base branch, labels, merge strategy).
   - **Exact files to be included** (and explicitly call out any unrelated/untracked files that will be excluded — never blindly run `git add -A` when unrelated files exist in the working tree).
   - **Full proposed commit message** (subject + detailed body) or **full proposed PR title, labels, and Markdown description**.
   - **Verification results** (exact Gradle/Detekt/test/ABI/Dokka commands run and their status).
4. **Wait for explicit approval** before executing each write action. When multiple sequential Git/GitHub actions are ready (e.g., commit, push, open PR, merge), present the full preview first and offer the actions as an **interactive multi-select checklist** (e.g. via `ask_question` with `is_multi_select: true`, without pre-marking options as `(Recommended)`) so the user can approve the exact subset in one step. If the user edits files before confirming, re-inspect `git status` / `git diff`, re-verify the build, and adjust the commit message to reflect their edits accurately.

---

## 1. Branching Model

- **`main`** — the single permanent branch. It must always compile, pass checks, and stay releasable. Stability for library consumers is defined by git tags (`vX.Y.Z`) and published Maven Central artifacts, not a `develop` branch.
- **Short-lived working branches** — branch from `main` for every task and delete immediately after merge:
  - `feat/<short-name>` — new public API or functionality
  - `fix/<short-name>` — bug fixes
  - `refactor/<short-name>` — internal restructuring without behavior changes
  - `docs/<short-name>` — documentation, proposals, and README updates
  - `chore/<short-name>` — CI, Gradle/build config, dependencies, skills, release prep
- **Stacked branches & squash-merge conflicts:** if a branch was stacked on another PR that was later squash-merged into `main`, replay only the branch's own commits cleanly with `git rebase --onto main <old-base-commit>` (after user confirmation) instead of merging duplicate commits.
- **Maintenance branches (`release/<major>.x`)** — do **not** create proactively. Only after `1.0.0`, if a hotfix is needed for an older major line while `main` has moved on to a newer major version:
  1. Fix the bug on `main` first (if still applicable).
  2. Create `release/<major>.x` from tag `v<major>.0.0` (or the latest patch tag on that line).
  3. `git cherry-pick` the fix into `release/<major>.x` and cut the patch GitHub Release (`v<major>.Y.Z`) from that branch.

---

## 2. Daily Development Workflow

1. **Start from latest `main`:**
   ```bash
   git checkout main
   git pull --ff-only
   git checkout -b feat/<short-name>
   ```
2. **Dependency stability policy:**
   - Always prefer **stable releases** for Gradle, Kotlin, libraries, and plugins. Do not adopt `-alpha`, `-beta`, or `-rc` versions unless explicitly approved by the user.
3. **Update ABI dumps when changing public API:**
   - Whenever public declarations or KMP targets are intentionally added, renamed, or removed, regenerate JVM (`.api`) and KLib (`.klib.api`) dumps and inspect `git diff lib/*/api/`:
     ```bash
     ./gradlew updateKotlinAbi
     ```
4. **Verify locally before committing or opening a PR** (matches `.github/workflows/build-and-check.yml` and `.github/workflows/docs.yml`):
   ```bash
   ./gradlew detekt compileCommonMainKotlinMetadata jvmTest checkKotlinAbi
   ```
   When KDocs, public API, or Dokka config changed, also verify strict Dokka generation (`failOnWarning = true`):
   ```bash
   ./gradlew dokkaGeneratePublicationHtml
   ```
   When multiplatform test suites (`commonTest`) changed on macOS, optionally verify native execution as well (`./gradlew macosArm64Test`).
5. **Stage-by-stage atomic commits:**
   - Split multi-step work into focused, self-contained commits (one logical change per commit). Verify checks before each commit and ask for explicit user approval with the full commit message preview.
6. **Merge strategy:**
   - Wait for `Build & Check` (`Detekt, Compile & Test`) to pass.
   - Use **Squash and merge** (1 PR = 1 clean commit on `main`) and delete the source branch.

---

## 3. Commit Message Rules

All commits must follow **Conventional Commits** with a **detailed, structured body** explaining *what* changed, *why* it was needed, and *what impact* it has.

### Subject Line
```text
<type>(<scope>)[!]: <concise imperative summary in lowercase>
```
- **Types:**
  - `feat` — new public API or functionality (minor bump)
  - `fix` — bug fix (patch bump)
  - `feat!` / `fix!` — breaking public API or behavior change (major bump after `1.0.0`)
  - `refactor`, `docs`, `test`, `chore`, `ci` — non-API changes
- **Scopes:** use module or concern names (`core`, `standard`, `safe`, `coroutines`, `core-coroutines`, `standard-coroutines`, `safe-coroutines`, `build`, `deps`, `ci`, `dokka`, `docs`, `release`, or comma-separated lists like `standard,safe,coroutines`).

### Body Structure (Required for Non-Trivial Commits)
```text
<type>(<scope>)[!]: <concise imperative summary>

What changed:
- Concrete list of modified/added files, APIs, config options, tests, and ABI dumps.

Why this change was needed:
- Motivation, problem being solved, upstream Kotlin/Gradle/library context, or design trade-offs.

BREAKING CHANGE: (include whenever `!` is used)
- Exact old -> new public API signatures and migration guidance.

Impact:
- Effect on downstream library consumers (source/binary ABI compatibility, KMP targets, compile-time checks, build speed).
- Exact local verification commands executed and their outcomes.
```

### Example Commit Message
```text
feat!(base,safe,coroutines): add mapError APIs and rename flatRecover family to flatMapError

What changed:
- Added error-mapping operators across 4 modules:
  - :lib:base: DataResult.mapError
  - :lib:safe: DataResult.mapErrorCatching
  - :lib:base-coroutines: Flow.mapResultError
  - :lib:safe-coroutines: Flow.mapResultErrorCatching
- Renamed flatRecover -> flatMapError, flatRecoverCatching -> flatMapErrorCatching,
  flatRecoverResult -> flatMapResultError, and flatRecoverResultCatching -> flatMapResultErrorCatching.
- Updated README.md, KDocs, multiplatform commonTest suites, and JVM/KLib ABI dumps.

Why this change was needed:
- Converting one error type E into another error type F previously required verbose .flatRecover { failure(...) } calls.
- Renaming flatRecover -> flatMapError establishes full symmetry: map/flatMap operate on values (T), mapError/flatMapError operate on errors (E), and recover always recovers Failure -> Success.

BREAKING CHANGE:
- Renamed flatRecover family to flatMapError across :lib:base, :lib:safe, :lib:base-coroutines, and :lib:safe-coroutines.

Impact:
- Symmetric error-transformation API with full contracts, return-value checker metadata, tests, and updated ABI dumps.
- Verified with ./gradlew detekt compileCommonMainKotlinMetadata jvmTest checkKotlinAbi and ./gradlew dokkaGeneratePublicationHtml.
```

---

## 4. Pull Request Rules

1. **Title:** use the exact same Conventional Commit format (`<type>(<scope>)[!]: <summary>`) because the repository uses **Squash and merge** and the PR title becomes the commit subject on `main`.
2. **Labels:** verify existing labels with `gh label list` and always attach matching labels from `.github/release.yml` so GitHub auto-generates categorized release notes:
   - `breaking-change` — any breaking API/ABI change (`feat!:` / `fix!:`)
   - `enhancement` — new features (`feat:`)
   - `bug` — bug fixes (`fix:`)
   - `documentation` — docs/README/KDoc (`docs:`)
   - `dependencies` — Gradle/Kotlin/library/plugin bumps
   - `chore` / `ci` — build config, skills, workflows
   - `ignore-for-release` — internal changes to exclude from release notes
3. **Structured PR Description Template:**
   ```markdown
   ## Summary
   1–3 sentences describing the goal and user-facing value of the PR.

   ### Added / Changed / Fixed
   - Grouped, scannable bullet list organized by module or area.

   ### Breaking Changes *(omit section if none)*
   - Exact `old -> new` mappings and migration notes.

   ### Documentation, Tests & ABI
   - Note test coverage updates, KDoc/README updates, and ABI dump changes.

   ## Verification
   - `./gradlew detekt compileCommonMainKotlinMetadata jvmTest checkKotlinAbi` — passed
   - `./gradlew dokkaGeneratePublicationHtml` (`failOnWarning = true`) — passed
   ```
4. **Creating PRs via `gh` CLI (only after user confirmation):**
   - Write the Markdown body to a scratch file and pass `--body-file <path>` to avoid shell-quoting issues:
     ```bash
     gh pr create --base main --head <branch> \
       --title "<conventional-title>" \
       --body-file <scratch-file> \
       --label <label1> [--label <label2>]
     ```

---

## 5. Versioning Strategy (SemVer)

- Version format: `X.Y.Z` for stable releases, `X.Y.Z-alpha01` / `X.Y.Z-beta01` / `X.Y.Z-rc01` for pre-releases.
- Git tags always include a leading `v` (`v0.3.0`, `v0.3.0-alpha07`). `.github/workflows/publish.yml` automatically strips the leading `v` and passes `-Pversion=<version>` to Gradle.
- Between releases, `gradle.properties` may hold either the last released version or the next `<next>-SNAPSHOT` version; `README.md` must **always** reference the **latest published stable version** (`X.Y.Z` — never `-SNAPSHOT` and never pre-releases such as `-alpha`, `-beta`, `-rc`).

---

## 6. Release Workflow (with `README.md` Update)

Follow these steps in order when cutting a new version (request explicit user confirmation before every commit, push, tag, or release creation):

### Step 1: Inspect state & pick `<version>`
1. Ensure working tree is clean on `main` (or `release/<major>.x` for a hotfix) and fetch tags:
   ```bash
   git status
   git fetch --tags
   ```
2. Check current `version=` in `gradle.properties`, recent tags (`git tag --sort=-v:refname | head -n 10`), and commits since the last tag (`git log <last-tag>..HEAD --oneline`).
3. Confirm target `<version>` (without leading `v`) and whether it is a pre-release (`-alpha`, `-beta`, `-rc`).

### Step 2: Run full quality gate
```bash
./gradlew detekt compileCommonMainKotlinMetadata jvmTest checkKotlinAbi
./gradlew dokkaGeneratePublicationHtml
```
Stop if anything fails.

### Step 3: Bump `gradle.properties` and update `README.md` (stable releases only)
1. Update `version=<version>` in `gradle.properties`.
2. **Only for stable releases (`X.Y.Z`)**: update **all** dependency version snippets in `README.md` to `<version>`:
   - Maven XML `<version>...</version>`
   - Gradle `<group>:<artifact>:<version>` (using `group` from `gradle.properties`)
   - Any other hardcoded version references.
   - Never write `-SNAPSHOT` or pre-release versions (`-alpha`, `-beta`, `-rc`) into `README.md` — keep `README.md` pinned to the latest published stable version during pre-release cycles.
   - Check if newly added public modules or API changes since the last release should also be reflected in `README.md` (confirm with the user before making structural doc edits).
3. Review the diff:
   ```bash
   git diff gradle.properties README.md
   ```

### Step 4: Commit & push release prep (after user confirmation)
1. Commit via a short PR (`chore/release-<version>`) or directly on `main`:
   ```bash
   git add gradle.properties README.md # omit README.md for pre-releases
   git commit -m "chore(release): prepare release v<version>"
   ```
2. Push and verify `Build & Check` is green on `main`.

### Step 5: Optional staging dry-run
For major/minor releases or publishing config changes, trigger `.github/workflows/publish.yml` via `workflow_dispatch` with `target: staging` to inspect artifacts in Maven Central Portal first.

### Step 6: Create GitHub Release (after user confirmation; triggers Publish & Docs)
Create a GitHub Release targeting the release commit with tag `v<version>`:
- With `gh` CLI (if available and authenticated):
  ```bash
  # Stable release
  gh release create "v<version>" --title "v<version>" --generate-notes

  # Pre-release (-alpha / -beta / -rc)
  gh release create "v<version>" --title "v<version>" --generate-notes --prerelease
  ```
- Or in GitHub Web UI: **Releases → Draft a new release** → tag `v<version>` on `main` → **Generate release notes** (uses `.github/release.yml`) → check **Set as a pre-release** if applicable → **Publish release**.

Publishing the GitHub Release automatically runs:
- `.github/workflows/publish.yml` — verifies and publishes all KMP targets to Maven Central Portal with `-Pversion=<version>`.
- `.github/workflows/docs.yml` — builds multi-module Dokka HTML docs (`:dokkaGeneratePublicationHtml`) and deploys `build/dokka/html` to `gh-pages`.

### Step 7: Post-release check & next cycle
1. Confirm both **Publish to Maven Central** and **Deploy Docs** workflows succeeded.
2. *(Optional, recommended for `1.0.0+`)* Bump `gradle.properties` to `<next>-SNAPSHOT` (`chore(release): prepare next development version <next>-SNAPSHOT`), leaving `README.md` on the latest published stable version.
