
# Project File Tree

This is the approved target structure, not a claim that every listed
implementation file already exists. The implementation has not started: the
only Java source currently present is the legacy `Main.java`; generated JSON
resources and automated tests are not present yet.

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
        │   │       ├── ExcelWorkbookSetup.java
        │   │       ├── GameData.java
        │   │       ├── GameDataConversionResult.java
        │   │       ├── GameDataFactory.java
        │   │       ├── GameDataLoader.java
        │   │       ├── GameDataSchema.java
        │   │       ├── GameDataUpdateChecker.java  # Development-time tool use only
        │   │       ├── GameDataValidationResult.java
        │   │       ├── GameDataValidator.java
        │   │       ├── GameDataVersionInfo.java
        │   │       ├── GameDefinitionRegistry.java
        │   │       ├── SheetSchema.java
        │   │       └── WorkbookSetupResult.java
        │   └── resources/
        │       ├── game-data/
        │       │   ├── manifest.json
        │       │   └── generated JSON files
        │       └── images/
        └── test/java/com/cardchess/    # Mirrors main-source packages
