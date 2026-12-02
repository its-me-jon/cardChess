package com.cardchess.model.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.BoardSide;
import com.cardchess.model.Player;
import com.cardchess.model.TestFixtures;
import com.cardchess.model.effects.AttackDefinition;
import com.cardchess.model.effects.EffectDefinition;
import com.cardchess.model.effects.SkillDefinition;
import com.cardchess.model.targeting.Targetable;
import com.cardchess.model.units.UnitDefinition;
import java.util.List;
import org.junit.jupiter.api.Test;

class CardDefinitionTest {
    @Test
    void createsInstancesLinkedToTheirDefinitionAndOwner() {
        CardDefinition definition = TestFixtures.cardDefinition("fireball");
        Player owner = TestFixtures.player(BoardSide.EAST);

        CardInstance instance = definition.createInstance(42, owner);

        assertSame(definition, instance.getDefinition());
        assertSame(owner, instance.getOwner());
        assertTrue(instance instanceof Targetable);
        assertEquals("fireball", definition.getId());
        assertThrows(IllegalArgumentException.class, () -> definition.createInstance(43, null));
        assertThrows(IllegalArgumentException.class, () -> new CardInstance(1, null, owner));
        assertThrows(IllegalArgumentException.class, () -> new CardInstance(1, definition, null));
    }

    @Test
    void concreteCardDefinitionsRetainTheirReferencedDefinitions() {
        Player owner = TestFixtures.player(BoardSide.WEST);
        UnitDefinition unit = TestFixtures.unitDefinition(10);
        CardDefinition unitCard = new UnitCardDefinition("unit-card", "unit-card", "Unit", unit);
        CardDefinition attackCard = new AttackCardDefinition(
                "attack-card", "attack-card", "Attack", new TestAttackDefinition());
        CardDefinition skillCard = new SkillCardDefinition(
                "skill-card", "skill-card", "Skill", new TestSkillDefinition());

        assertSame(unitCard, unitCard.createInstance(1, owner).getDefinition());
        assertSame(attackCard, attackCard.createInstance(2, owner).getDefinition());
        assertSame(skillCard, skillCard.createInstance(3, owner).getDefinition());
    }

    @Test
    void concreteCardDefinitionsRejectMissingReferences() {
        assertThrows(IllegalArgumentException.class,
                () -> new UnitCardDefinition("id", "unit", "Unit", null));
        assertThrows(IllegalArgumentException.class,
                () -> new AttackCardDefinition("id", "attack", "Attack", null));
        assertThrows(IllegalArgumentException.class,
                () -> new SkillCardDefinition("id", "skill", "Skill", null));
    }

    private static final class TestAttackDefinition extends AttackDefinition {
        private TestAttackDefinition() {
            super("attack", "attack", "Attack", List.<EffectDefinition>of(), 1, false);
        }

        @Override
        public String generateDescription() {
            return "test attack";
        }
    }

    private static final class TestSkillDefinition extends SkillDefinition {
        private TestSkillDefinition() {
            super("skill", "skill", "Skill", List.<EffectDefinition>of(), 1, false);
        }

        @Override
        public String generateDescription() {
            return "test skill";
        }
    }
}
