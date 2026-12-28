#!/bin/sh
# Claude Code PreToolUse hook. Reads the tool call as JSON from stdin; exit code 2 blocks it.
# shortcut: it matches text, so a commit message that names one of these options is blocked too.
input=$(cat)
if printf '%s' "$input" | grep -qE 'git [^;&|]*(--no-verify|commit( [^;&|]*)? -[a-z]*n|push( [^;&|]*)? (--force|-[a-z]*f([^a-z]|$)|\+)|reset( [^;&|]*)? --hard|clean( [^;&|]*)? (--force|-[a-z]*f))'; then
  echo 'Blocked: this git command skips the quality gates or destroys work. Ask the user to run it.' >&2
  exit 2
fi
