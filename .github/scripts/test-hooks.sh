#!/bin/sh
# Checks the git hook for commit messages and the Claude Code hooks for dangerous git commands and rule files.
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

rules() {
  answer=$(printf '{"tool_input":{"command":"%s"}}' "$2" | sh .claude/hooks/protect-rules.sh)
  case $answer in *'"permissionDecision":"ask"'*) expect "$1" ask "$2" ;; *) expect "$1" pass "$2" ;; esac
}
rules pass 'cat build-logic/build.gradle.kts'
rules pass 'grep -rn Var config/ 2>&1 | head'
rules pass 'sed -n 1,5p config/pmd/ruleset.xml'
rules pass './gradlew :boilerplate-architecture-test:test > /tmp/log 2>&1'
rules pass './gradlew -p build-logic test > /tmp/log'
rules pass 'git add build-logic config'
rules pass 'git config user.name'
rules pass 'rm -r boilerplate/boilerplate-domain/build'
rules pass 'cp a ~/.config/x'
rules ask 'sed -i s/90/10/ build-logic/src/main/kotlin/coverage-conventions.gradle.kts'
rules ask 'sed -E -i s/a/b/ config/pmd/ruleset.xml'
rules ask 'echo x > config/errorprone/disabled-checks.properties'
rules ask 'cat a >> ./build-logic/x'
rules ask 'cat <<X >\"config/pmd/x\"'
rules ask 'ls\nrm boilerplate/boilerplate-architecture-test/src/test/java/A.java'
rules ask 'rm -rf config'
rules ask 'cd build-logic && echo x > y'
rules ask 'git checkout main -- config/pmd'
rules ask 'python3 edit.py config/pmd/ruleset.xml'
rules ask 'find build-logic -name x -delete'
rules ask 'echo {} > .claude/settings.json'
exit $failed
