#!/bin/sh
# Claude Code PreToolUse hook. Asks the user before a shell command changes the files that hold the rules.
# The rules in permissions.ask cover the editing tools, but not the shell.
# shortcut: it matches text, so a script that hides the path gets through. Use the sandbox when that matters.
files='((build-logic|architecture-test)([^:]|$)|(^|[^[:alnum:]_.-])config/|\.claude/(settings\.json|hooks))'
enters='(cd|rm|mv|pushd) (-[a-zA-Z]+ )*(\./)?config([^[:alnum:]]|$)'
writes='(^|[^[:alnum:]_.-])(rm|mv|cp|ln|tee|dd|truncate|install|rsync|patch|unlink|python3?|node) '
writes="$writes"'|(sed|perl)( [^;&|]*)? (-[a-zA-Z]*i|--in-place)|find [^;&|]*-delete'
writes="$writes"'|git [^;&|]*(checkout|restore|rm|mv|apply) '
input=$(sed -E -e 's/\\[nt]/ /g' -e 's/[0-9]*>&[0-9-]//g')
has() { printf '%s' "$input" | grep -qE -e "$1"; }
if { has "$files|$enters" && has "$writes"; } \
  || has "> *[^ ;&|]*$files" \
  || has "(cd|pushd) [^;&|]*(build-logic|architecture-test|config).*>"; then
  reason='This command can change the rules of the build. Only the user decides that.'
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse",'
  printf '"permissionDecision":"ask","permissionDecisionReason":"%s"}}\n' "$reason"
fi
