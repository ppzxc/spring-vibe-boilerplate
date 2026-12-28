#!/bin/sh
# Checks the git hook for commit messages and the Claude Code hook for dangerous git commands.
cd "$(dirname "$0")/../.." || exit 1
failed=0
expect() { [ "$1" = "$2" ] || { echo "expected exit $1 but got $2: $3" >&2; failed=1; }; }

message() { printf '%s\n' "$2" > "$file"; sh .githooks/commit-msg "$file" 2> /dev/null; expect "$1" $? "$2"; }
file=$(mktemp)
message 0 'feat: add a to-do'
message 0 'fix(http)!: change the status'
message 0 'Merge branch main'
message 1 'add a to-do'
message 1 'feature: add a to-do'
rm "$file"

command() {
  printf '{"tool_input":{"command":"%s"}}' "$2" | sh .claude/hooks/block-dangerous-git.sh 2> /dev/null
  expect "$1" $? "$2"
}
command 0 'git commit -m \"feat: add\"'
command 0 'git push -u origin feature'
command 0 'git reset --soft HEAD~1'
command 0 './gradlew build && git status'
command 0 'git commit --amend --no-edit'
command 0 'git commit -m \"feat: add read-only view\"'
command 0 'git push origin feature-f'
command 0 'git commit -m \"docs: clean up-front costs\"'
command 2 'git commit --no-verify -m x'
command 2 'git commit -m x -n'
command 2 'git push -uf origin main'
command 2 'git clean --force'
command 2 'git commit -n -m x'
command 2 'git commit -anm x'
command 2 'git push --force-with-lease'
command 2 'git push -f'
command 2 'git push origin +main'
command 2 'git -C dir reset --hard HEAD'
command 2 'cd x && git clean -fd'
exit $failed
