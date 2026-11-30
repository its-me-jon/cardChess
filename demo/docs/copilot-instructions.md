
# Card Chess - Copilot Instructions

## 1. Project Overview

Card Chess is a Java-based strategy game using JavaFX for its graphical interface.

The project uses:
- Java and Maven
- JavaFX
- PlantUML for architecture and sequence diagrams
- Excel workbooks for game definition data
- JSON files for converted game data

The UML diagrams in `docs/uml/` describe the intended architecture.

## 2. Architecture Guidelines

- Follow the existing UML diagrams and documented design decisions.
- Maintain separation between the model, view, controller, and data packages.
- Keep classes focused on their intended responsibilities.
- Avoid introducing unnecessary classes, interfaces, factories, or abstractions.
- Do not duplicate responsibilities across classes.
- Prefer extending the existing architecture over introducing an alternative design.

## Project File and Package Organization

Follow the canonical project file tree documented in the project instructions.

### Root organization

- `.github/` contains GitHub and Copilot configuration.
- `docs/uml/` contains PlantUML architecture and sequence diagrams.
- `src/main/java/` contains application source code.
- `src/main/resources/` contains application resources.
- `src/test/java/` contains automated tests.
- `pom.xml` manages Maven configuration and dependencies.

### Java package responsibilities

- `com.cardchess`: Application entry points.
- `com.cardchess.controller`: Game coordination, startup, and controller logic.
- `com.cardchess.view`: JavaFX views and UI components.
- `com.cardchess.model`: Core gameplay model and game logic.
- `com.cardchess.data`: Game definition data management, Excel processing, JSON loading, validation, and registries.

### Organization rules

- Place new classes in the package corresponding to their primary responsibility.
- Keep model logic independent of JavaFX presentation classes.
- Keep UI-specific logic out of model classes.
- Keep Excel and JSON processing out of gameplay model classes.
- Organize tests to mirror the corresponding main-source packages.
- Do not create additional packages or reorganize existing packages without a clear reason.
- Do not place multiple unrelated public classes in the same source file.
- Keep filenames consistent with their public class names.
- Update the project file tree and relevant UML diagrams when an agreed structural change is made.

## 3. UML and Documentation

- Treat `CardChess.puml` as the master class diagram.
- Use the focused UML diagrams for additional implementation details.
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
- Do not introduce additional stacking policies, duration types, or duration fields without approval.

## 8. Data Management

- Excel workbooks are the editable source of game definitions.
- JSON files are generated from the workbook data.
- Validate data before using it to construct game definitions.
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

## 10. Testing

- Write unit tests for game rules and individual model components.
- Test edge cases, invalid actions, and interactions between systems.
- Test status-effect stacking, duration, expiration, and modifiers.
- Test event queue ordering and triggered ability execution.
- Test Excel validation, conversion, and JSON loading.
- Avoid relying exclusively on manual GUI testing.

## 11. Implementation Process

- Implement the project incrementally.
- Work on one subsystem at a time.
- Before implementing a subsystem, identify its dependencies.
- Do not generate placeholder implementations for unfinished dependencies without documenting them.
- Run Maven tests after implementing each meaningful subsystem.
- Resolve compilation errors and failing tests before proceeding.
- Report any differences between the implementation and the UML.
- Do not make unapproved architectural changes.
