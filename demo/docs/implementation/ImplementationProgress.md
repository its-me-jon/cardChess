# Implementation Progress

## Completed
- [x] Core project foundation (Maven project configured for Java 23)
- [x] Core game model design (master UML and agreed game rules)
- [x] Pre-implementation audit
- [x] Architecture and data-contract decisions
- [x] Architecture documentation aligned with the approved project layout
- [x] Stage 0.4 documentation and architecture verification
- [x] Stage 0.5 JUnit 5 test infrastructure and testing conventions
- [x] Stage 0.6A Maven reporting configuration
- [x] Stage 0.6C GitHub Actions workflow configuration
- [x] Stage 0.6D final assignment review
- [x] Stage 1 core game model and unit tests
- [x] Stage 1 review corrections: Player Unit definition validation, deck
  composition validation, and Board-managed position synchronization
- [x] Feature F01 action validation, limited to EndTurnAction eligibility;
  test and implementation commits were merged to main in PR #3
  (merge commit `649c843`)
- [x] Feature F16 Event Dispatching generic event, listener, and FIFO
  dispatcher core implemented and merged to main in PR #4
  (merge commit `60e7110`)
- [x] M1.1-M1.4 workbook validation, semantic validation, JSON contract,
  conversion, and failure-safe publication
- [x] M1.5 runtime loading of the published JSON presentation dataset

## In Progress
- None

## Not Started
- Match initialization and game startup integration
- [ ] Remaining gameplay definitions and runtime behavior
- [ ] Player and card gameplay transitions
- [ ] Targeting
- [ ] Concrete event payloads, event producers, controller integration, and
  trigger resolution
- [ ] Effect execution
- [ ] Status effects
- [ ] Triggered abilities
- [ ] Movement and stat calculations
- [ ] Action validation for actions beyond EndTurnAction, delivered alongside
  their corresponding movement, combat, skill, ability, and card-play features
- [ ] Gameplay execution
- [ ] JavaFX UI

## Assignment Testing and Reporting Status

### Completed and locally verified

- JUnit Jupiter is test-scoped, Surefire is configured with
  `testFailureIgnore` set to `false`, and JaCoCo attaches its agent during the
  test lifecycle.
- Javadoc generation and JaCoCo reporting are configured through the Maven
  Site lifecycle. Java 23 and the existing JavaFX configuration are preserved.
- `mvn clean test` completed successfully after the Stage 1 review
  corrections. Surefire reported 41 tests, with no failures, errors, or skips.
- `mvn site` completed successfully and generated
  `target/site/reports/apidocs/index.html` and
  `target/site/jacoco/index.html`.
- Updated JaCoCo coverage is 72.85% instruction (1,264/1,735), 75.31% line
  (302/401), and 76.61% branch (190/248). All three measures exceed 60%.
- Javadoc generation succeeded with three missing-comment warnings, all for
  the pre-existing `Main` class and its default constructor/main method.
- Maven Site warned that the project-info report plugin has no configured
  version and the project has no URL. These warnings did not prevent report
  generation.
- The GitHub Actions workflow is present at `.github/workflows/build.yaml`.
  It runs on pushes and pull requests, uses Java 23, runs tests before Site,
  checks the report paths, warns when JaCoCo output is unavailable, and
  uploads the available reports.
- After the EndTurnAction validation implementation, the focused
  `ActionValidatorTest` passed 5/5 tests and `mvn test` passed all 46 tests.
  `git diff --check` also passed. The test commit is `6b6d3aa`, the
  implementation commit is `e96dc6a`, and PR #3 was merged at `649c843`.
- The F16 generic event, listener, and FIFO dispatcher core is complete and
  merged to `main`. Focused tests passed 10/10 and the full `mvn test` suite
  passed 56/56; `git diff --check` passed. The test-only commit is `5403e8a`,
  the implementation commit is `6352c7c`, and the merge commit is `60e7110`.
- M1.5 loads the active packaged JSON dataset, validates it before model
  construction, resolves definition references in dependency order, and
  returns an immutable `GameData` aggregate only after complete success.
  Non-empty ability and status-effect registries remain out of scope.

### Outstanding

- Stage 1 establishes the core model and structural references only. Combat,
  card-play transitions, status/effect execution, targeting, concrete event
  payloads, event producers, controller integration, trigger resolution, turn
  advancement, startup orchestration, and UI integration remain unimplemented.
- The workflow has not been executed by GitHub Actions; only its configuration
  and local Maven behavior have been reviewed.

## Deferred Decisions
- [ ] Define missing BURN status effect data.
- [ ] Define FLAME_BODY trigger and effects.
- [ ] Define trigger-condition parameters and condition-combination semantics.
- [ ] Define how card-play target selections map to per-effect target rules.
- [ ] Define discard-card selection when an effect requires a choice.
- [ ] Specify exact status-effect duration refresh behavior, including EXTEND and KEEP_LONGER.
- [ ] Define which card zones (hand, draw pile, discard pile) carry status effects and receive duration updates.
- [ ] Define passive ability behavior beyond prohibiting manual activation.
- [ ] Specify line-of-sight behavior at exact grid-corner crossings.
- [ ] Specify UnitCard deployment timing relative to any other card effects.

## Implementation Notes
- The Maven project root is `demo/`; retain that layout.
- The master UML is authoritative. Stage 1 implements the approved core
  contracts; directly referenced ability, effect, status, and targeting types
  remain structural where their gameplay behavior is deferred.
- `StatusEffectHolder` and `Modifiable` retain their UML/API declarations, but
  Player, UnitInstance, and CardInstance do not implement them until runtime
  instance construction, storage, and access contracts are designed.
- Model subpackages and the six-workbook development-time conversion workflow are approved.
- Normal gameplay loads generated JSON resources and does not modify packaged resources.
- The FIFO event dispatcher must exist before status-effect expiration events are published or triggered abilities are resolved.
- `Main.java` remains a minimal JavaFX entry point; it is not connected to the
  implemented model.
- Game setup parameters, including player count, board size, side assignment, Player Unit placement, deck construction, and opening hand size, are established in `GameRules.md`.
- The original lowercase master diagram filename is `cardChess.puml`; Stage 0.4 restores that capitalization consistently.
- Record important implementation choices that do not change the agreed architecture.
