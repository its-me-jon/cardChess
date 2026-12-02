package com.cardchess.data;

import java.util.List;

final class GameDataSchema {
    static final int HEADER_ROW_INDEX = 1;

    static final List<WorkbookSchema> WORKBOOKS = List.of(
            new WorkbookSchema("Definitions.xlsx", List.of(
                    new SheetSchema(
                            "Cards",
                            List.of("ID", "Identifier", "DisplayName", "CardType", "DefinitionIdentifier")),
                    new SheetSchema(
                            "Units",
                            List.of(
                                    "ID",
                                    "Identifier",
                                    "DisplayName",
                                    "MaxHealth",
                                    "Attacks",
                                    "Skills",
                                    "Ability",
                                    "MovementPattern",
                                    "MaxDistance",
                                    "CanJumpOverOccupiedSpaces",
                                    "IsPlayerUnit")),
                    new SheetSchema("Abilities", List.of("ID", "Identifier", "DisplayName", "ActivationType")),
                    new SheetSchema(
                            "Attacks",
                            List.of("ID", "Identifier", "DisplayName", "MaxRange", "RequiresLineOfSight")),
                    new SheetSchema(
                            "Skills",
                            List.of("ID", "Identifier", "DisplayName", "MaxRange", "RequiresLineOfSight")))),
            new WorkbookSchema("Effects.xlsx", List.of(
                    new SheetSchema(
                            "AbilityEffects",
                            List.of(
                                    "SourceID",
                                    "AbilityName",
                                    "EffectType",
                                    "TargetSpecification",
                                    "SelectionMethod",
                                    "SelectionPattern",
                                    "Amount",
                                    "UnitTypeIdentifiers",
                                    "StatusEffectIdentifier")),
                    new SheetSchema(
                            "AttackEffects",
                            List.of(
                                    "SourceID",
                                    "AttackName",
                                    "EffectType",
                                    "TargetSpecification",
                                    "SelectionMethod",
                                    "SelectionPattern",
                                    "Amount",
                                    "UnitTypeIdentifiers",
                                    "StatusEffectIdentifier")),
                    new SheetSchema(
                            "SkillEffects",
                            List.of(
                                    "SourceID",
                                    "SkillName",
                                    "EffectType",
                                    "TargetSpecification",
                                    "SelectionMethod",
                                    "SelectionPattern",
                                    "Amount",
                                    "UnitTypeIdentifiers",
                                    "StatusEffectIdentifier")))),
            new WorkbookSchema("AbilityTriggers.xlsx", List.of(
                    new SheetSchema("AbilityTriggers", List.of("AbilityTriggerID", "AbilityID", "EventType")),
                    new SheetSchema(
                            "AbilityTriggerConditions",
                            List.of("AbilityTriggerID", "ConditionType", "Parameter")))),
            new WorkbookSchema("References.xlsx", List.of(
                    new SheetSchema("ReferenceData", List.of()))),
            new WorkbookSchema("Relationships.xlsx", List.of(
                    new SheetSchema("UnitAttacks", List.of()),
                    new SheetSchema("UnitSkills", List.of()))),
            new WorkbookSchema("StatusEffects.xlsx", List.of(
                    new SheetSchema(
                            "StatusEffects",
                            List.of(
                                    "ID",
                                    "Identifier",
                                    "DisplayName",
                                    "StackingPolicy",
                                    "DurationType",
                                    "Duration",
                                    "DurationRefreshRule")),
                    new SheetSchema(
                            "StatusEffectBehaviors",
                            List.of(
                                    "StatusEffectIdentifier",
                                    "BehaviorType",
                                    "StatType",
                                    "FlatAmount",
                                    "Multiplier",
                                    "ActionType",
                                    "MovementPattern",
                                    "MovementDistanceReduction",
                                    "CanJumpOverOccupiedSpaces")))));

    private GameDataSchema() {
    }

    record WorkbookSchema(String fileName, List<SheetSchema> sheets) {
    }

    record SheetSchema(String name, List<String> requiredHeaders) {
    }
}
