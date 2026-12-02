# Card Chess Repository Instructions

## Authoritative project guidance

Follow these existing files rather than duplicating their detailed contents:

- `demo/docs/implementation/CopilotInstructions.md` for architecture,
  packages, Java/Maven conventions, data handling, and testing standards.
- `demo/docs/diagram/cardChess.puml` and the focused UML diagrams under
  `demo/docs/diagram/` for approved structure and APIs.
- `demo/docs/implementation/GameRules.md` and the gameplay-flow diagrams for
  approved game behavior.
- `demo/docs/implementation/ProjectFileTree.md` for repository and package
  organization.
- `demo/docs/implementation/ImplementationProgress.md` for completed,
  in-progress, deferred, and outstanding work.

The Maven project root is `demo/`. Preserve the model/view/controller/data
separation and existing package responsibilities. Do not duplicate or move
responsibilities, add unnecessary abstractions, or make architectural changes
without approval. If sources conflict, a rule or dependency is unclear, or
testability requires a design decision, report the evidence and stop for
approval rather than inventing behavior.

Preserve documented deferred functionality and unresolved decisions. Do not
silently expand scope, mark partial work complete, weaken tests, or implement a
deferred feature as a shortcut.

## Mandatory sequential feature workflow

Work on one approved feature at a time. Resume from the actual repository,
branch, commit, pull-request, and progress-document state; do not repeat
completed stages or assume an approval applies to a different feature.

1. Inspect only files relevant to the candidate feature, its dependencies, and
   the applicable approved rules and diagrams. Identify existing behavior,
   missing behavior, dependencies, ambiguities, and a manageable scope.
2. Present the feature recommendation, scope, dependencies, unresolved
   decisions, and proposed test plan. Stop for explicit user approval before
   changing files.
3. Only after scope approval, protect existing work, synchronize local `main`
   with `origin/main`, and create a dedicated feature branch from the updated
   `main`. Do not overwrite or discard unrelated work.
4. Before creating or modifying tests, present the specific test plan and wait
   for explicit approval. Then work test-only: do not modify production code.
   Run the focused Maven tests and distinguish expected behavior failures from
   compilation, setup, or unrelated failures. Review test quality and report
   results. Wait for approval before committing tests.
5. Commit only the approved tests, using a clear test-only message such as
   `Add unit tests for [feature]`. Verify the commit contains only test files.
   Stop and wait for approval before implementation.
6. After approval, implement only the approved feature. Do not weaken or remove
   tests. Run focused tests first, then the full Maven suite, and run
   `git diff --check`. Update directly related UML or documentation when
   required by the approved design, and record feature progress accurately.
   Report results and wait for approval before committing implementation.
7. Commit implementation separately, using a clear message such as
   `Implement [feature]`. Verify the commit contents and that the test-only
   commit remains separate. Wait for explicit approval before pushing or
   creating a pull request.
8. After integration approval, push the feature branch and prepare a pull
   request targeting `main`. Report its URL and status. Do not merge until the
   user explicitly approves the merge and strategy.
9. After the approved merge, synchronize local `main` with `origin/main`,
   verify the merge and feature commits, confirm the worktree is clean, and
   update progress documentation if needed. Recommend the next feature, but do
   not start it until the user approves a new workflow.

At every approval checkpoint, stop and wait. Never commit, push, create a pull
request, merge, or delete a branch without explicit approval for that action.
Never begin another feature before the current feature is merged and verified.

## Credit-conscious execution

- Reuse these project documents and verified prior findings; do not repeatedly
  inspect the entire repository.
- Read only feature-relevant files and avoid unrelated reviews or refactoring.
- Run focused tests before the full suite, and do not repeat successful tests
  without a reason.
- Keep progress reports concise and report blockers or design conflicts
  directly.
