#!/usr/bin/env python3
"""Antigravity PreToolUse hook enforcing explicit user approval (force_ask)
for all Git and GitHub CLI (gh) write/mutating operations.

Reads the PreToolUse JSON payload from stdin and writes the hook decision JSON
to stdout:
- {"decision": "force_ask", "reason": "..."} when a guarded Git/GitHub write
  command is detected anywhere in the shell command line.
- {"decision": "allow"} for all other commands so default sandbox policies apply.
"""

from __future__ import annotations

import json
import os
import re
import sys
from typing import Iterable

# Git subcommands that mutate repository history, refs, or remotes.
GIT_ALWAYS_GUARDED = {
    "commit",
    "push",
    "merge",
    "rebase",
    "cherry-pick",
    "revert",
    "reset",
    "clean",
    "am",
    "apply",
}

# Git global options that consume a following argument token.
GIT_GLOBAL_OPTS_WITH_VALUE = {
    "-C",
    "-c",
    "--git-dir",
    "--work-tree",
    "--namespace",
    "--super-prefix",
    "--config-env",
}

# Mutating flags for `git branch`.
GIT_BRANCH_MUTATING_FLAGS = {
    "-d",
    "-D",
    "--delete",
    "-m",
    "-M",
    "--move",
    "-c",
    "-C",
    "--copy",
    "-u",
    "--set-upstream-to",
    "--unset-upstream",
    "--edit-description",
}

# Read-only flags for `git branch`.
GIT_BRANCH_READONLY_FLAGS = {
    "-a",
    "--all",
    "-r",
    "--remotes",
    "-l",
    "--list",
    "-v",
    "-vv",
    "--verbose",
    "--show-current",
    "--merged",
    "--no-merged",
    "--contains",
    "--no-contains",
    "--points-at",
    "--format",
    "--sort",
    "--color",
    "--no-color",
    "--column",
    "--no-column",
    "--abbrev",
    "--no-abbrev",
}

# Read-only `gh <group> <action>` pairs; any other `gh` invocation triggers force_ask.
GH_READONLY_COMMANDS: dict[str, set[str]] = {
    "auth": {"status"},
    "label": {"list"},
    "pr": {"list", "view", "status", "checks", "diff"},
    "issue": {"list", "view", "status"},
    "release": {"list", "view"},
    "run": {"list", "view", "watch"},
    "workflow": {"list", "view"},
    "repo": {"list", "view"},
    "search": {"code", "commits", "issues", "prs", "repos"},
}

GH_TOP_LEVEL_READONLY = {"status", "version", "help", "--version", "--help", "-h"}

WRAPPER_BINARIES = {"env", "command", "nohup", "sudo", "time", "exec"}
ENV_ASSIGNMENT_RE = re.compile(r"^[A-Za-z_][A-Za-z0-9_]*=.*$")


def split_shell_segments(command_line: str) -> list[list[str]]:
    """Split a shell command string into individual command token lists,
    respecting single quotes, double quotes, and backslash escapes.
    """
    segments: list[list[str]] = []
    current_tokens: list[str] = []
    current_buf: list[str] = []
    in_single = False
    in_double = False
    escaped = False
    i = 0
    n = len(command_line)

    def flush_token() -> None:
        if current_buf:
            current_tokens.append("".join(current_buf))
            current_buf.clear()

    def flush_segment() -> None:
        flush_token()
        if current_tokens:
            segments.append(list(current_tokens))
            current_tokens.clear()

    while i < n:
        ch = command_line[i]

        if escaped:
            current_buf.append(ch)
            escaped = False
            i += 1
            continue

        if in_single:
            if ch == "'":
                in_single = False
            else:
                current_buf.append(ch)
            i += 1
            continue

        if in_double:
            if ch == "\\":
                escaped = True
            elif ch == '"':
                in_double = False
            else:
                current_buf.append(ch)
            i += 1
            continue

        # Outside quotes
        if ch == "\\":
            escaped = True
            i += 1
        elif ch == "'":
            in_single = True
            i += 1
        elif ch == '"':
            in_double = True
            i += 1
        elif ch in (";", "\n"):
            flush_segment()
            i += 1
        elif ch in ("&", "|"):
            if i + 1 < n and command_line[i + 1] == ch:
                flush_segment()
                i += 2
            else:
                flush_segment()
                i += 1
        elif ch.isspace():
            flush_token()
            i += 1
        else:
            current_buf.append(ch)
            i += 1

    flush_segment()
    return segments


def strip_wrappers(tokens: list[str]) -> list[str]:
    """Strip leading env var assignments and common wrapper commands."""
    idx = 0
    while idx < len(tokens):
        tok = tokens[idx]
        if ENV_ASSIGNMENT_RE.match(tok):
            idx += 1
            continue
        base = os.path.basename(tok)
        if base in WRAPPER_BINARIES:
            idx += 1
            # Skip flags to wrapper binaries like `env -i` or `sudo -u root`
            while idx < len(tokens) and tokens[idx].startswith("-"):
                idx += 1
            continue
        break
    return tokens[idx:]


def inspect_git(args: list[str]) -> str | None:
    """Return matched operation description if a git command is mutating, else None."""
    idx = 0
    while idx < len(args):
        tok = args[idx]
        if tok in GIT_GLOBAL_OPTS_WITH_VALUE:
            idx += 2
            continue
        if any(tok.startswith(opt + "=") for opt in GIT_GLOBAL_OPTS_WITH_VALUE):
            idx += 1
            continue
        if tok.startswith("-"):
            idx += 1
            continue
        break

    if idx >= len(args):
        return None

    subcmd = args[idx]
    rest = args[idx + 1 :]

    if subcmd in GIT_ALWAYS_GUARDED:
        return f"git {subcmd}"

    if subcmd == "tag":
        mutating_tag_flags = (
            "-d",
            "--delete",
            "-a",
            "--annotate",
            "-s",
            "--sign",
            "-u",
            "--local-user",
            "-f",
            "--force",
            "-m",
            "--message",
            "-F",
            "--file",
        )
        if any(
            tok in mutating_tag_flags or tok.startswith(("--message=", "--file=", "--local-user="))
            for tok in rest
        ):
            return "git tag"
        readonly_tag_flags = ("-l", "--list", "-v", "--verify")
        if any(tok in readonly_tag_flags for tok in rest):
            return None
        non_flag_args = [tok for tok in rest if not tok.startswith("-")]
        if non_flag_args:
            return "git tag"
        return None

    if subcmd == "branch":
        if any(
            tok in GIT_BRANCH_MUTATING_FLAGS or tok.startswith("--set-upstream-to=")
            for tok in rest
        ):
            return "git branch (modify/delete)"
        # Positional branch name without read-only listing flags creates a branch.
        non_flag_args = [tok for tok in rest if not tok.startswith("-")]
        if non_flag_args and not any(tok in GIT_BRANCH_READONLY_FLAGS for tok in rest):
            return "git branch (create)"
        return None

    if subcmd == "remote":
        if not rest or rest[0] in ("-v", "--verbose", "show", "get-url"):
            return None
        return f"git remote {rest[0]}"

    if subcmd == "stash":
        if rest and rest[0] in ("drop", "clear"):
            return f"git stash {rest[0]}"
        return None

    return None


def inspect_gh(args: list[str]) -> str | None:
    """Return matched operation description if a gh command is not explicitly read-only."""
    positional = [tok for tok in args if not tok.startswith("-")]
    if not positional:
        return None

    first = positional[0]
    if first in GH_TOP_LEVEL_READONLY:
        return None

    if first in GH_READONLY_COMMANDS:
        if len(positional) >= 2 and positional[1] in GH_READONLY_COMMANDS[first]:
            return None
        sub = positional[1] if len(positional) >= 2 else ""
        return f"gh {first} {sub}".strip()

    sub = positional[1] if len(positional) >= 2 else ""
    return f"gh {first} {sub}".strip()


def find_guarded_operations(command_line: str) -> list[str]:
    """Inspect all command segments in a shell command line and return matched operations."""
    matches: list[str] = []
    for raw_tokens in split_shell_segments(command_line):
        tokens = strip_wrappers(raw_tokens)
        if not tokens:
            continue
        binary = os.path.basename(tokens[0])
        rest = tokens[1:]
        match: str | None = None
        if binary == "git":
            match = inspect_git(rest)
        elif binary == "gh":
            match = inspect_gh(rest)
        if match and match not in matches:
            matches.append(match)
    return matches


def main() -> int:
    try:
        payload = json.load(sys.stdin)
    except Exception:
        print('{"decision": "allow"}')
        return 0

    tool_call = payload.get("toolCall") or {}
    args = tool_call.get("args") or {}
    command_line = args.get("CommandLine") or args.get("commandLine") or ""
    if not isinstance(command_line, str) or not command_line.strip():
        print('{"decision": "allow"}')
        return 0

    matches = find_guarded_operations(command_line)
    if matches:
        joined = ", ".join(matches)
        output = {
            "decision": "force_ask",
            "reason": (
                f"Git/GitHub write operation detected ({joined}). "
                "Explicit user approval is required per library-git-flow policy."
            ),
        }
        print(json.dumps(output))
        return 0

    print('{"decision": "allow"}')
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
