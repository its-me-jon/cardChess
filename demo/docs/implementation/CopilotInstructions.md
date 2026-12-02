
# Card Chess - Copilot Instructions

## 1. Project Overview

Card Chess is a Java-based strategy game using JavaFX for its graphical interface.

The project uses:
- Java and Maven
- JavaFX
- PlantUML for architecture and sequence diagrams
- Excel workbooks for game definition data
- JSON files for converted game data

The Maven project is rooted at `demo/`. Structural UML diagrams are in
`demo/docs/diagram/`, gameplay flows are in `demo/docs/gameplay-flows/`, and
implementation documentation is in `demo/docs/implementation/`.

## 2. Architecture Guidelines

- Follow the existing UML diagrams and documented design decisions.
- Maintain separation between the model, view, controller, and data packages.
- Keep classes focused on their intended responsibilities.
- Avoid introducing unnecessary classes, interfaces, factories, or abstractions.
- Do not duplicate responsibilities across classes.
- Prefer extending the existing architecture over introducing an alternative design.

## Project File and Package Organization

Follow `demo/docs/implementation/ProjectFileTree.md`. Paths for Maven sources,
resources, game data, and the POM are relative to the Maven root, `demo/`.

### Repository and Maven organization

- `README.md` and `.vscode/` are at the repository root.
- `demo/pom.xml` manages Maven configuration and dependencies.
- `demo/game-data/` contains the six editable Excel workbooks.
- `demo/docs/diagram/` contains the master and focused structural UML diagrams.
- `demo/docs/gameplay-flows/` contains gameplay and status-effect flow diagrams.
- `demo/docs/implementation/` contains implementation guidance and game rules.
- `demo/src/main/java/` contains application source code.
- `demo/src/main/resources/game-data/` contains generated JSON resources.
- `demo/src/test/java/` contains automated tests.

### Java package responsibilities

- `com.cardchess`: Application entry points.
- `com.cardchess.controller`: Game coordination, startup, and controller logic.
- `com.cardchess.view`: JavaFX views and UI components.
- `com.cardchess.model`: Shared game state, board, player, and definition contracts.
- `com.cardchess.model.actions`: Actions, action types, and action validation.
- `com.cardchess.model.abilities`: Ability definitions, trigger conditions, and resolution.
- `com.cardchess.model.agents`: Player decision-making agents.
- `com.cardchess.model.cards`: Card definitions, instances, and deck lists.
- `com.cardchess.model.effects`: Effect sources, definitions, behaviors, and execution.
- `com.cardchess.model.events`: Game events, listeners, and FIFO dispatch.
- `com.cardchess.model.movement`: Movement rules and movement calculations.
- `com.cardchess.model.status`: Status effects, modifiers, and stat calculations.
- `com.cardchess.model.targeting`: Targetable objects and target-selection rules.
- `com.cardchess.model.units`: Unit definitions and runtime instances.
- `com.cardchess.data`: Game definition data management, Excel processing, JSON loading, validation, and registries.

### Organization rules

- Place new classes in the package corresponding to their primary responsibility.
- Keep model logic independent of JavaFX presentation classes.
- Keep UI-specific logic out of model classes.
- Keep Excel and JSON processing out of gameplay model classes.
- Organize tests to mirror the corresponding main-source packages.
- Use the model subpackages listed above. Do not add other packages or move class
  responsibilities without approval.
- Do not place multiple unrelated public classes in the same source file.
- Keep filenames consistent with their public class names.
- Update the project file tree and relevant UML diagrams when an agreed structural change is made.

## 3. UML and Documentation

- Treat `demo/docs/diagram/cardChess.puml` as the master class diagram.
- Use the focused diagrams in `demo/docs/diagram/` and the flow diagrams in
  `demo/docs/gameplay-flows/` for additional implementation details.
- Keep implementation consistent with the diagrams.
- If a required behavior is not sufficiently defined, identify the ambiguity instead of inventing a design.
- If implementation requires an architectural change, explain the proposed change before applying it.
- Update affected UML diagrams when an agreed architectural change is implemented.

## 4. Definitions and Runtime Instances

- Definition classes represent reusable game data.
- Instance classes represent objects created during gameplay.
- Do not store temporary gameplay state in definition objects.
- Runtime instances should reference their corresponding definitions.
- Definition identifiers and runtime instance identifiers are separate concepts.

## 5. Gameplay Architecture

- GameController coordinates gameplay and turn transitions.
- Player manages its cards, decks, and card piles.
- PlayerAgent handles player decision-making.
- ActionValidator validates actions before execution.
- EffectExecutor coordinates effect execution.
- EffectBehaviorRegistry provides the appropriate behavior for each EffectType.
- GameEventDispatcher manages the event queue.
- AbilityTriggerResolver handles triggered abilities.
- StatusEffectManager manages status-effect application, stacking, duration, and removal.
- StatCalculator and MovementCalculator calculate effective values using active modifiers.

Do not move responsibilities between these classes without an agreed design change.

## 6. Game Events

- Events are queued rather than processed immediately when published.
- Events generated during event processing are appended to the existing queue.
- Events are processed in FIFO order.
- Do not recursively process newly generated events.
- GameController determines when the event queue is processed.
- Complete the current action or operation before processing its resulting events.
- Implement the FIFO dispatcher before integrating status-effect expiration
  event publication or triggered ability resolution.
- Automatic card draws and effect-driven card draws must both publish one CardDrawnEvent per successfully drawn card.

## 7. Status Effects

- STACK_COUNT and INDEPENDENT are separate stacking policies.
- Numerical modifiers scale with stack count.
- Action restrictions remain active regardless of stack count.
- TURN_COUNT effects decrement at the end of each player's turn.
- PERMANENT effects do not decrement.
- Expired effects must be removed before their expiration events are processed.
- Status-effect modifiers must stop contributing when their source effect is removed.
- Follow the documented duration refresh rules.
- Which card zones carry status effects and receive duration updates, including
  hands and draw/discard piles, remains unresolved; do not assume behavior.
- Do not introduce additional stacking policies, duration types, or duration fields without approval.

## 8. Data Management

- The six Excel workbooks in `demo/game-data/` are one editable source dataset.
- The `Units` worksheet in `Definitions.xlsx` is authoritative for unit-to-attack
  and unit-to-skill relationships. Do not use `UnitAttacks` or `UnitSkills` in
  `Relationships.xlsx` as alternative sources.
- `GameDataManagementTool` validates, converts, and publishes the workbook set
  during development. Validate cross-workbook references and generated JSON
  before publication.
- Publish generated JSON under `demo/src/main/resources/game-data/` only after
  the complete dataset passes validation. A failed validation must not partially
  replace the currently published dataset.
- Normal gameplay loads generated JSON resources. It does not convert workbooks,
  check workbook updates, or modify packaged resources at runtime.
- Identify datasets using the approved manifest fields: `datasetId`,
  `schemaVersion`, `converterVersion`, `workbooks` (filename and SHA-256 per
  workbook), and `datasetHash`. Diagnostic timestamps must not affect
  `datasetHash`.
- Load dependencies in the correct order.
- Do not silently substitute missing or invalid definitions with defaults.
- Keep workbook schemas, converters, validators, loaders, and factories consistent.

## 9. Code Quality

- Use meaningful names consistent with the UML.
- Keep methods focused and reasonably sized.
- Use appropriate access modifiers.
- Avoid unnecessary static state.
- Use enums where the design specifies fixed sets of values.
- Document non-obvious logic and important game rules.
- Handle errors explicitly.
- Do not add dependencies without explaining why they are needed.

## 10. Documentation and Testing Standards

### Javadoc

- Write Javadoc for public classes, interfaces, enums, records, and methods.
- Explain responsibilities, behavior, contracts, parameters, return values, and
  exceptions where applicable.
- Document non-obvious algorithms, constraints, and important implementation
  decisions.
- Avoid redundant comments that simply restate the code.
- Keep documentation synchronized with implementation changes.

### Unit Testing

- Use JUnit 5.
- Write unit tests alongside each implementation stage rather than postponing
  testing until the end.
- Follow the Arrange–Act–Assert pattern.
- Use descriptive test method names.
- Test normal behavior, boundary conditions, and invalid inputs.
- Use parameterized tests when appropriate.
- Keep tests independent and deterministic.
- Avoid unnecessary mocking of simple model classes.
- Organize tests under `src/test/java/` using the same package structure as
  `src/main/java/`.
- Test status-effect stacking, duration, expiration, and modifiers.
- Test event queue ordering and triggered ability execution.
- Test Excel validation, conversion, and JSON loading.
- Avoid relying exclusively on manual GUI testing.

### Implementation Requirements

A feature is not considered complete merely because its code compiles.

Before marking an implementation stage complete:

1. Relevant tests must exist.
2. Tests must pass.
3. Public API documentation must be present.
4. Known limitations and unimplemented behavior must be recorded.
5. Implementation progress must be updated.

## 11. Implementation Process

- Implement the project incrementally.
- Work on one subsystem at a time.
- Before implementing a subsystem, identify its dependencies.
- Implement status-effect definitions, instances, stacking, modifiers, and
  duration handling independently where possible. Integrate expiration-event
  publication only after the FIFO dispatcher exists; triggered abilities must
  use that dispatcher.
- Do not generate placeholder implementations for unfinished dependencies without documenting them.
- Run Maven tests after implementing each meaningful subsystem.
- Resolve compilation errors and failing tests before proceeding.
- Report any differences between the implementation and the UML.
- Do not make unapproved architectural changes.

## AI-Assisted Development Efficiency

### Primary objective
Conserve Copilot credits and context while delivering the Card Chess MVP. Prioritize implementation work that directly contributes to a playable, presentable application.

### Division of responsibilities
- Use Copilot for repository inspection, source-code changes, project-specific tests, builds, and Git operations.
- Use existing project documentation and approved decisions rather than rediscovering established architecture.
- Keep design, planning, implementation specifications, and architectural review focused and avoid unnecessary exploratory work.

### Workflow
- Prefer one focused implementation-and-test task over multiple proposal, API-contract, test-plan, and implementation stages.
- Separate stages only when a genuine architectural decision or dependency requires approval.
- Do not repeat completed investigations unless new evidence creates a specific uncertainty.
- Reuse existing APIs and project conventions.
- Avoid unnecessary abstractions, speculative generalization, and unrelated refactoring.
- Batch closely related changes when doing so reduces repeated repository inspection.

### Testing and verification
- Run focused tests during implementation.
- Run the full Maven suite at meaningful milestone boundaries.
- Avoid redundant build and verification commands.
- Add tests proportionate to the risk and scope of the change.

### Reporting
Keep completion reports concise. Include only:
- Files changed.
- Implementation completed.
- Test/build results.
- Failures, blockers, or deviations.
- Git status.

Do not repeat established architecture, provide lengthy implementation narratives, or propose unrelated improvements.

### Scope and approval
- Follow approved architecture, UML, project instructions, and documented decisions.
- Do not silently change approved contracts or expand milestone scope.
- Stop at requested approval checkpoints.
- Never commit, push, create PRs, or merge unless explicitly authorized.
- Prefer the smallest implementation that satisfies the current MVP requirements.

### MVP priority
Prioritize:
1. Runtime data loading.
2. Core gameplay.
3. JavaFX graphics and interaction.
4. Essential presentation polish.

Defer functionality that is not necessary for the two-player, shared-computer MVP.