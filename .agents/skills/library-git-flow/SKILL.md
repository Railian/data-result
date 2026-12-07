---
name: library-git-flow
description: >-
  Defines the Git Flow and development lifecycle for the KMP library.
  Use this skill whenever creating feature/fix branches, naming commits or PRs,
  merging changes into main, handling hotfixes/maintenance branches, bumping library
  versions, updating README.md for a new version, or publishing a release to Maven Central.
---

# Library Git Flow

Trunk-Based / GitHub Flow workflow for developing, versioning, and releasing.

---

## 1. Branching Model

- **`main`** — the single permanent branch. It must always compile, pass checks, and stay releasable. Stability for library consumers is defined by git tags (`vX.Y.Z`) and published Maven Central artifacts, not a `develop` branch.
- **Short-lived working branches** — branch from `main` for every task and delete immediately after merge:
  - `feat/<short-name>` — new public API or functionality
  - `fix/<short-name>` — bug fixes
  - `refactor/<short-name>` — internal restructuring without behavior changes
  - `docs/<short-name>` — documentation and README updates
  - `chore/<short-name>` — CI, Gradle/build config, dependencies, release prep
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
2. **Verify locally before opening a PR** (matches `.github/workflows/build-and-check.yml`):
   ```bash
   ./gradlew detekt compileCommonMainKotlinMetadata jvmTest checkKotlinAbi
   ```
3. **Commits & Pull Requests (Conventional Commits):**
   - Prefix PR titles and commits with:
     - `feat:` — new feature (minor bump)
     - `fix:` — bug fix (patch bump)
     - `feat!:` / `fix!:` — breaking change (major bump after `1.0.0`)
     - `refactor:`, `docs:`, `test:`, `chore:`, `ci:` — non-API changes
   - Add GitHub PR labels matching `.github/release.yml` (`breaking-change`, `enhancement`, `bug`, `documentation`, `dependencies`, `chore`, `ci`) so GitHub auto-generates categorized release notes.
4. **Merge strategy:**
   - Wait for `Build & Check` (`Detekt, Compile & Test`) to pass.
   - Use **Squash and merge** (1 PR = 1 clean commit on `main`) and delete the source branch.

---

## 3. Versioning Strategy (SemVer)

- Version format: `X.Y.Z` for stable releases, `X.Y.Z-alpha01` / `X.Y.Z-beta01` / `X.Y.Z-rc01` for pre-releases.
- Git tags always include a leading `v` (`v0.3.0`, `v0.3.0-alpha07`). `.github/workflows/publish.yml` automatically strips the leading `v` and passes `-Pversion=<version>` to Gradle.
- Between releases, `gradle.properties` may hold either the last released version or the next `<next>-SNAPSHOT` version; `README.md` must **always** reference the **latest published stable version** (`X.Y.Z` — never `-SNAPSHOT` and never pre-releases such as `-alpha`, `-beta`, `-rc`).

---

## 4. Release Workflow (with `README.md` Update)

Follow these steps in order when cutting a new version:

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

### Step 4: Commit & push release prep
1. Commit via a short PR (`chore/release-<version>`) or directly on `main`:
   ```bash
   git add gradle.properties README.md # omit README.md for pre-releases
   git commit -m "chore(release): prepare release v<version>"
   ```
2. Push and verify `Build & Check` is green on `main`.

### Step 5: Optional staging dry-run
For major/minor releases or publishing config changes, trigger `.github/workflows/publish.yml` via `workflow_dispatch` with `target: staging` to inspect artifacts in Maven Central Portal first.

### Step 6: Create GitHub Release (triggers Publish & Docs)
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
- `.github/workflows/docs.yml` — builds multi-module Dokka HTML docs and deploys to `gh-pages`.

### Step 7: Post-release check & next cycle
1. Confirm both **Publish to Maven Central** and **Deploy Docs** workflows succeeded.
2. *(Optional, recommended for `1.0.0+`)* Bump `gradle.properties` to `<next>-SNAPSHOT` (`chore(release): prepare next development version <next>-SNAPSHOT`), leaving `README.md` on the latest published stable version.
