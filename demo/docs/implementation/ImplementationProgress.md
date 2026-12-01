# Implementation Progress

## Completed
- [x] Core project foundation (Maven project configured for Java 23)
- [x] Core game model design (master UML and agreed game rules)
- [x] Pre-implementation audit
- [x] Architecture and data-contract decisions
- [x] Architecture documentation aligned with the approved project layout
- [x] Stage 0.4 documentation and architecture verification

## In Progress
- None. Game implementation has not started.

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
- Replacing the existing legacy `Main.java` is part of implementation; retain it as a reference until that work begins.
- Game setup parameters, including player count, board size, side assignment, Player Unit placement, deck construction, and opening hand size, are established in `GameRules.md`.
- The original lowercase master diagram filename is `cardChess.puml`; Stage 0.4 restores that capitalization consistently.
- Record important implementation choices that do not change the agreed architecture.
