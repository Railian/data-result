# Repository Agent Guidelines

- **Mandatory Git & GitHub Approval Gate:** Never execute Git or GitHub write operations (`git commit`, `git push`, `gh pr create/edit/merge/close`, `gh release create`, `git tag`, `git rebase`, `git merge`, `git reset`, or branch modification/deletion) without explicit user confirmation.

- **Preview Before Confirming:** Before asking for approval, always present the target branch, exact files to include/exclude, full proposed commit message or PR title/labels/description, and verification results.

- **Git Flow Skill:** For any branching, commits, PRs, versioning, or releases, always read and follow `.agents/skills/library-git-flow/SKILL.md`.

- **Documentation Skill:** Whenever writing, updating, or reviewing KDoc, `Module.md`, or Dokka configuration, always read and follow `.agents/skills/library-documentation/SKILL.md`.
