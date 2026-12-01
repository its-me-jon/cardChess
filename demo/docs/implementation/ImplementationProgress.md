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

## In Progress
- Game implementation has not started.
- Stage 0.6B meaningful unit tests and the assignment's 60% coverage target
  remain outstanding.

## Not Started
- [ ] Definitions and runtime instances
- [ ] Player and card management
- [ ] Targeting
- [ ] Event system
- [ ] Effect execution
- [ ] Status effects
- [ ] Triggered abilities
- [ ] Movement and stat calculations
- [ ] Action validation
- [ ] Gameplay execution
- [ ] Game data management
- [ ] Game startup
- [ ] JavaFX UI

## Assignment Testing and Reporting Status

### Completed and locally verified

- JUnit Jupiter is test-scoped, Surefire is configured with
  `testFailureIgnore` set to `false`, and JaCoCo attaches its agent during the
  test lifecycle.
- Javadoc generation and JaCoCo reporting are configured through the Maven
  Site lifecycle. Java 23 and the existing JavaFX configuration are preserved.
- `mvn clean test` completed successfully. Surefire reported that there were
  no tests to run because `src/test/java/` has no test sources.
- `mvn site` completed successfully and generated
  `target/site/reports/apidocs/index.html`. Javadoc emitted missing-comment
  warnings for the current `Main` class; generation was successful.
- The GitHub Actions workflow is present at `.github/workflows/build.yaml`.
  It runs on pushes and pull requests, uses Java 23, runs tests before Site,
  checks the report paths, warns when JaCoCo output is unavailable, and
  uploads the available reports.

### Outstanding

- The only implemented Java source is the minimal JavaFX `Main` entry point;
  it contains no independently testable gameplay behavior. No artificial
  tests have been added.
- No JaCoCo execution data was produced, so
  `target/site/jacoco/index.html` was not generated and a coverage percentage
  cannot be measured. The assignment's 60% coverage requirement is not met.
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
- [ ] Confirm how datasetId relates to the deterministic datasetHash.

## Implementation Notes
- The Maven project root is `demo/`; retain that layout.
- The master UML is authoritative. Record and approve any UML deviations before implementing them.
- Model subpackages and the six-workbook development-time conversion workflow are approved.
- Normal gameplay loads generated JSON resources and does not modify packaged resources.
- The FIFO event dispatcher must exist before status-effect expiration events are published or triggered abilities are resolved.
- `Main.java` is currently a minimal JavaFX entry point; no Card Chess gameplay behavior has been implemented.
- Game setup parameters, including player count, board size, side assignment, Player Unit placement, deck construction, and opening hand size, are established in `GameRules.md`.
- The original lowercase master diagram filename is `cardChess.puml`; Stage 0.4 restores that capitalization consistently.
- Record important implementation choices that do not change the agreed architecture.
