---
mode: agent
description: Run the next Card Chess feature through the approval-gated TDD workflow
---

# Card Chess — Next Feature Workflow

Work through exactly one Card Chess feature using the repository instructions
in `.github/copilot-instructions.md` and the authoritative project documents it
references. Reuse verified findings and the actual Git/PR state. Do not
re-inspect the whole repository, repeat completed stages, or assume approval
for one feature applies to another.

Follow the stages below in order. **At every stated checkpoint, stop and wait
for explicit user approval before proceeding.** Do not implement multiple
features in one run.

## A. Inspect and recommend

- Check the current branch, worktree, relevant recent commits/PR state, and
  `demo/docs/implementation/ImplementationProgress.md`.
- Inspect only the candidate feature's relevant implementation, tests,
  authoritative UML, game rules, and project instructions.
- Identify what already exists, what is missing, dependencies, deferred work,
  and unresolved design/testability questions.
- Recommend one appropriate next feature and a manageable scope. Do not change
  files.

## B. Present scope and request approval

Present the feature scope, existing behavior, dependencies, exclusions,
unresolved decisions, and intended completion criteria. Do not invent
requirements or proceed past an unresolved design decision.

**Stop and wait for approval of the feature and scope.**

## C. Synchronize main and create the feature branch

Only after scope approval:

- Preserve unrelated work; stop if changes conflict with the task.
- Verify the worktree state. Do not discard or overwrite user changes.
- Synchronize local `main` with `origin/main` using a safe fast-forward.
- Create a descriptive dedicated feature branch from the synchronized `main`.
- Confirm the branch and clean starting state.

Do not create a branch before scope approval. If synchronization or branch
creation is blocked, report the exact issue and stop.

## D. Approve test plan, then complete the test-only stage

### D1. Test-plan approval

Before creating or modifying any test file, present a focused test plan. Map
each proposed test to an approved behavior, note relevant normal, invalid,
boundary, and state-preservation cases, and identify any testability gap.

**Stop and wait for explicit approval of the test plan. Do not write tests yet.**

### D2. Tests only

After test-plan approval:

- Create or modify test files only. Do not change production code or unrelated
  files.
- Follow the existing JUnit and test conventions.
- Run the focused Maven test selector from `demo/` (or use
  `mvn -f demo/pom.xml ...` from the repository root).
- Confirm expected missing-behavior failures and distinguish them from
  compilation failures, broken setup, or unrelated regressions. Do not invent
  workarounds for invalid tests or missing dependencies.
- Review tests for valid fixtures, precise assertions, design alignment, and
  unintended API assumptions.

Report test files, behaviors covered, results, and any issues.
**Stop and wait for explicit approval before creating the test-only commit.**

### D3. Test-only commit

After approval, commit only the reviewed test files with a message such as
`Add unit tests for [feature]`. Verify the commit contains tests only and
confirm the working-tree state.

Report the commit hash and results.
**Stop and wait for explicit approval before implementing the feature.**

## E. Implement and verify

Only after the test-only commit is approved:

- Implement only the approved feature and its directly required call sites.
- Preserve existing behavior, project patterns, approved design, and deferred
  functionality. Do not weaken or remove tests.
- Stop and report if implementation reveals a conflict with approved UML,
  rules, or an unresolved design decision.
- Update only directly related UML/documentation when required. Keep
  `ImplementationProgress.md` accurate without marking deferred or partial
  work complete.
- Run the focused Maven tests first, then the complete Maven test suite. Run
  `git diff --check`; do not rerun successful commands without a reason.

Report changed files, focused and full test results, documentation updates, and
remaining issues.
**Stop and wait for explicit approval before creating the implementation
commit.**

## F. Commit, verify, and prepare the pull request

After implementation-commit approval:

- Review the final diff and stage only approved feature files.
- Commit implementation separately with a message such as
  `Implement [feature]`.
- Verify the commit contains only intended implementation/documentation files,
  the test-only commit remains separate, and the worktree status is understood.
- Report the implementation commit hash and verification.

**Stop and wait for explicit integration approval before pushing or creating
the pull request.**

After integration approval, push the feature branch and create a pull request
targeting `main`. Include a concise summary, verification results, and deferred
scope. Report the PR URL and status.

**Do not merge the pull request. Stop and wait for explicit merge approval.**

## G. Merge, synchronize, and stop before the next feature

Only after explicit merge approval:

- Merge using the user-approved strategy; preserve the feature commits as
  requested.
- Confirm the PR is merged and closed.
- Synchronize local `main` with `origin/main`.
- Verify the merge commit and both separate feature commits are in history.
- Run `git status` and confirm the worktree is clean.
- Update implementation progress/documentation if needed, then verify the
  resulting repository state.
- Report the merge commit, PR status, synchronized branch, history checks, and
  final worktree status.
- Recommend the next appropriate feature based on the updated sources of truth.

**Do not delete branches or start the next feature. Stop and wait for approval
to begin another workflow.**

## Safety and efficient-use rules

- Never commit, push, create a pull request, merge, or delete a branch without
  explicit approval for that specific action.
- Never overwrite unrelated changes or use destructive Git operations to
  obtain a clean worktree.
- Do not skip stages, combine the test and implementation commits, or proceed
  through an approval gate on implied consent.
- Use approved UML, `GameRules.md`, and implementation documentation as the
  sources of truth. If evidence conflicts or is insufficient, stop and ask.
- Inspect only relevant files, reuse prior verified findings, avoid unrelated
  architectural reviews, and keep reports concise.
