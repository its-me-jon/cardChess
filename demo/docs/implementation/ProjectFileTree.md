
# Project File Tree

The tree below describes the current implementation and approved target
structure. M1.1 through M1.5 cover workbook validation, conversion/publication,
and runtime JSON loading. Gameplay execution, match initialization, and UI
integration remain planned.

## Current implementation

Implemented model source files are under `src/main/java/com/cardchess/model/`:

- Core model: `Board`, `BoardSide`, `GameDefinition`, `GameOutcome`,
  `GameResult`, `GameState`, `Player`, and `Position`.
- `abilities/`: `AbilityDefinition`, `AbilityTriggerDefinition`,
  `ActivationType`, and `TriggerConditionDefinition`.
- `actions/`: `ActionValidationResult`, `ActionType`, `ActionValidator`,
  `EndTurnAction`, and `GameAction`. Action validation currently covers
  EndTurnAction eligibility only.
- `agents/`: `PlayerAgent`.
- `cards/`: `AttackCardDefinition`, `CardDefinition`, `CardInstance`,
  `DeckList`, `SkillCardDefinition`, and `UnitCardDefinition`.
- `effects/`: `AttackDefinition`, `DataBackedAttackDefinition`,
  `DataBackedSkillDefinition`, `EffectDefinition`, `EffectSource`,
  `EffectSourceDefinition`, `EffectType`, and `SkillDefinition`.
- `events/`: `GameEvent`, `GameEventDispatcher`, `GameEventListener`, and
  `GameEventType`. Concrete event payloads and producer integration remain
  deferred.
- `movement/`: `MovementPattern` and `MovementRules`.
- `status/`: structural status-effect and modifier definitions, instances,
  interfaces, and enums. Holder/modifier implementations and runtime behavior
  remain deferred.
- `targeting/`: `Targetable`, `TargetSelectionMethod`,
  `TargetSelectionPattern`, `TargetSelectionRule`, and `TargetSpecification`.
- `units/`: `UnitDefinition` and `UnitInstance`.

The `com.cardchess.data/` package contains workbook validation and conversion,
JSON/manifest validation and publication, and runtime loading through
`GameDataLoader`, `GameDataFactory`, `GameData`, and `GameDefinitionRegistry`.
M1.5 loads the packaged presentation dataset; non-empty ability and
status-effect registries remain unsupported.

Automated tests mirror implemented packages under `src/test/java/com/cardchess/`.
`TestFixtures` supplies shared model test data. The remainder of the tree is
the approved future project layout, not a claim that those planned files are
implemented.

cardChess/                                  # Git repository root
├── .gitignore
├── .vscode/
├── README.md
└── demo/                                   # Maven project root
    ├── pom.xml
    ├── game-data/                          # Editable source dataset
    │   ├── Definitions.xlsx
    │   ├── Effects.xlsx
    │   ├── References.xlsx
    │   ├── Relationships.xlsx
    │   ├── StatusEffects.xlsx
    │   └── AbilityTriggers.xlsx
    ├── docs/
    │   ├── diagram/                        # Structural UML diagrams
    │   │   ├── cardChess.puml
    │   │   ├── ActionsAndGameControl.puml
    │   │   ├── CardsUnitsAndEffects.puml
    │   │   ├── CoreGameModel.puml
    │   │   ├── GameStartupProcess.puml
    │   │   └── ViewAndUI.puml
    │   ├── gameplay-flows/
    │   │   ├── GameplayExecutionFlow.puml
    │   │   └── StatusEffectLifecycle.puml
    │   └── implementation/
    │       ├── CopilotInstructions.md
    │       ├── GameRules.md
    │       ├── ImplementationProgress.md
    │       └── ProjectFileTree.md
    └── src/
        ├── main/
        │   ├── java/com/cardchess/
        │   │   ├── Main.java
        │   │   ├── GameDataManagementTool.java
        │   │   ├── controller/
        │   │   │   ├── GameController.java
        │   │   │   └── GameStartupCoordinator.java
        │   │   ├── view/
        │   │   │   ├── GameLayout.java
        │   │   │   ├── PlayerArea.java
        │   │   │   ├── BoardView.java
        │   │   │   ├── HandView.java
        │   │   │   ├── PileView.java
        │   │   │   ├── DrawPileView.java
        │   │   │   ├── DiscardPileView.java
        │   │   │   ├── CardView.java
        │   │   │   └── StartupView.java
        │   │   ├── model/
        │   │   │   ├── Board.java
        │   │   │   ├── BoardSide.java
        │   │   │   ├── GameDefinition.java
        │   │   │   ├── GameOutcome.java
        │   │   │   ├── GameResult.java
        │   │   │   ├── GameState.java
        │   │   │   ├── Player.java
        │   │   │   ├── Position.java
        │   │   │   ├── actions/
        │   │   │   │   ├── ActionValidationResult.java
        │   │   │   │   ├── ActionValidator.java
        │   │   │   │   ├── ActionType.java
        │   │   │   │   ├── EndTurnAction.java
        │   │   │   │   ├── GameAction.java
        │   │   │   │   ├── MoveUnitAction.java
        │   │   │   │   ├── PlayCardAction.java
        │   │   │   │   ├── UseAbilityAction.java
        │   │   │   │   ├── UseAttackAction.java
        │   │   │   │   └── UseSkillAction.java
        │   │   │   ├── abilities/
        │   │   │   │   ├── AbilityDefinition.java
        │   │   │   │   ├── AbilityTriggerDefinition.java
        │   │   │   │   ├── AbilityTriggerResolver.java
        │   │   │   │   ├── ActivationType.java
        │   │   │   │   ├── DamagedUnitIsAbilityOwnerCondition.java
        │   │   │   │   ├── DamageAmountCondition.java
        │   │   │   │   ├── DeadUnitIsAbilityOwnerCondition.java
        │   │   │   │   ├── DeadUnitIsEnemyCondition.java
        │   │   │   │   ├── EventSourceIsEnemyCondition.java
        │   │   │   │   └── TriggerConditionDefinition.java
        │   │   │   ├── agents/
        │   │   │   │   ├── CPUPlayerAgent.java
        │   │   │   │   ├── HumanPlayerAgent.java
        │   │   │   │   └── PlayerAgent.java
        │   │   │   ├── cards/
        │   │   │   │   ├── AttackCardDefinition.java
        │   │   │   │   ├── CardDefinition.java
        │   │   │   │   ├── CardInstance.java
        │   │   │   │   ├── DeckList.java
        │   │   │   │   ├── SkillCardDefinition.java
        │   │   │   │   └── UnitCardDefinition.java
        │   │   │   ├── effects/
        │   │   │   │   ├── ApplyStatusEffectBehavior.java
        │   │   │   │   ├── AttackDefinition.java
        │   │   │   │   ├── DataBackedAttackDefinition.java
        │   │   │   │   ├── DataBackedSkillDefinition.java
        │   │   │   │   ├── DamageEffectBehavior.java
        │   │   │   │   ├── DiscardCardEffectBehavior.java
        │   │   │   │   ├── DrawCardEffectBehavior.java
        │   │   │   │   ├── EffectBehavior.java
        │   │   │   │   ├── EffectBehaviorRegistry.java
        │   │   │   │   ├── EffectContext.java
        │   │   │   │   ├── EffectDefinition.java
        │   │   │   │   ├── EffectExecutor.java
        │   │   │   │   ├── EffectSource.java
        │   │   │   │   ├── EffectSourceDefinition.java
        │   │   │   │   ├── EffectType.java
        │   │   │   │   ├── HealEffectBehavior.java
        │   │   │   │   └── SkillDefinition.java
        │   │   │   ├── events/
        │   │   │   │   ├── CardDrawnEvent.java
        │   │   │   │   ├── CardPlayedEvent.java
        │   │   │   │   ├── GameEvent.java
        │   │   │   │   ├── GameEventDispatcher.java
        │   │   │   │   ├── GameEventListener.java
        │   │   │   │   ├── GameEventType.java
        │   │   │   │   ├── StatusEffectExpiredEvent.java
        │   │   │   │   ├── TurnStartedEvent.java
        │   │   │   │   ├── UnitDamagedEvent.java
        │   │   │   │   └── UnitDiedEvent.java
        │   │   │   ├── movement/
        │   │   │   │   ├── MovementCalculator.java
        │   │   │   │   ├── MovementPattern.java
        │   │   │   │   └── MovementRules.java
        │   │   │   ├── status/
        │   │   │   │   ├── ActionRestrictionDefinition.java
        │   │   │   │   ├── DurationRefreshRule.java
        │   │   │   │   ├── DurationType.java
        │   │   │   │   ├── Modifiable.java
        │   │   │   │   ├── MovementRuleModifierDefinition.java
        │   │   │   │   ├── StackingPolicy.java
        │   │   │   │   ├── StatCalculator.java
        │   │   │   │   ├── StatModifierDefinition.java
        │   │   │   │   ├── StatModifierInstance.java
        │   │   │   │   ├── StatType.java
        │   │   │   │   ├── StatusEffectBehaviorDefinition.java
        │   │   │   │   ├── StatusEffectDefinition.java
        │   │   │   │   ├── StatusEffectHolder.java
        │   │   │   │   ├── StatusEffectInstance.java
        │   │   │   │   └── StatusEffectManager.java
        │   │   │   ├── targeting/
        │   │   │   │   ├── Targetable.java
        │   │   │   │   ├── TargetSelection.java
        │   │   │   │   ├── TargetSelectionMethod.java
        │   │   │   │   ├── TargetSelectionPattern.java
        │   │   │   │   ├── TargetSelectionRule.java
        │   │   │   │   └── TargetSpecification.java
        │   │   │   └── units/
        │   │   │       ├── UnitDefinition.java
        │   │   │       └── UnitInstance.java
        │   │   └── data/
        │   │       ├── ColumnSchema.java
        │   │       ├── ColumnType.java
        │   │       ├── ExcelGameDataConverter.java
        │   │       ├── ExcelWorkbookDataReader.java
        │   │       ├── ExcelWorkbookHeaderReader.java
        │   │       ├── ExcelWorkbookSetup.java
        │   │       ├── GameData.java
        │   │       ├── GameDataConversionResult.java
        │   │       ├── GameDataFactory.java
        │   │       ├── GameDataLoader.java
        │   │       ├── GameDataManagementTool.java
        │   │       ├── GameDataJsonValidator.java
        │   │       ├── GameDataPublisher.java
        │   │       ├── GameDataSchema.java
        │   │       ├── GameDataSemanticValidator.java
        │   │       ├── GameDataUpdateChecker.java  # Development-time tool use only
        │   │       ├── GameDataValidationResult.java
        │   │       ├── GameDataValidator.java
        │   │       ├── GameDataVersionInfo.java
        │   │       ├── GameDefinitionRegistry.java
        │   │       ├── SheetSchema.java
        │   │       └── WorkbookSetupResult.java
        │   └── resources/
        │       ├── game-data/
        │       │   ├── active-dataset.json
        │       │   └── datasets/{datasetId}/{datasetHash}/
        │       │       ├── manifest.json
        │       │       └── six generated JSON registry files
        │       └── images/
        └── test/java/com/cardchess/    # Mirrors main-source packages
