package com.cardchess.model.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cardchess.model.BoardSide;
import com.cardchess.model.Player;
import com.cardchess.model.TestFixtures;
import com.cardchess.model.cards.CardInstance;
import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.units.UnitInstance;
import org.junit.jupiter.api.Test;

class GameEventPayloadTest {
    @Test
    void unitDamagedEventExposesItsFieldsAndType() {
        Player player = player();
        UnitInstance damagedUnit = unit(player, "damaged");
        EffectSource source = player;
        int damageAmount = 12;

        UnitDamagedEvent event = new UnitDamagedEvent(damagedUnit, source, damageAmount);

        assertEquals(GameEventType.UNIT_DAMAGED, event.getType());
        assertSame(damagedUnit, event.getDamagedUnit());
        assertSame(source, event.getSource());
        assertEquals(damageAmount, event.getDamageAmount());
    }

    @Test
    void unitDamagedEventRejectsNullRequiredReferences() {
        Player player = player();
        UnitInstance damagedUnit = unit(player, "damaged");

        assertThrows(IllegalArgumentException.class,
                () -> new UnitDamagedEvent(null, player, 12));
        assertThrows(IllegalArgumentException.class,
                () -> new UnitDamagedEvent(damagedUnit, null, 12));
    }

    @Test
    void unitDiedEventExposesItsFieldsAndType() {
        Player player = player();
        UnitInstance deadUnit = unit(player, "dead");
        EffectSource killer = player;

        UnitDiedEvent event = new UnitDiedEvent(deadUnit, killer);

        assertEquals(GameEventType.UNIT_DIED, event.getType());
        assertSame(deadUnit, event.getDeadUnit());
        assertSame(killer, event.getKiller());
    }

    @Test
    void unitDiedEventRejectsNullRequiredReferences() {
        Player player = player();
        UnitInstance deadUnit = unit(player, "dead");

        assertThrows(IllegalArgumentException.class,
                () -> new UnitDiedEvent(null, player));
        assertThrows(IllegalArgumentException.class,
                () -> new UnitDiedEvent(deadUnit, null));
    }

    @Test
    void cardPlayedEventExposesItsFieldsAndType() {
        Player player = player();
        CardInstance card = card(player, 1);

        CardPlayedEvent event = new CardPlayedEvent(player, card);

        assertEquals(GameEventType.CARD_PLAYED, event.getType());
        assertSame(player, event.getPlayer());
        assertSame(card, event.getCard());
    }

    @Test
    void cardPlayedEventRejectsNullRequiredReferences() {
        Player player = player();
        CardInstance card = card(player, 1);

        assertThrows(IllegalArgumentException.class,
                () -> new CardPlayedEvent(null, card));
        assertThrows(IllegalArgumentException.class,
                () -> new CardPlayedEvent(player, null));
    }

    @Test
    void cardDrawnEventExposesItsFieldsAndType() {
        Player player = player();
        CardInstance card = card(player, 2);

        CardDrawnEvent event = new CardDrawnEvent(player, card);

        assertEquals(GameEventType.CARD_DRAWN, event.getType());
        assertSame(player, event.getPlayer());
        assertSame(card, event.getCard());
    }

    @Test
    void cardDrawnEventRejectsNullRequiredReferences() {
        Player player = player();
        CardInstance card = card(player, 2);

        assertThrows(IllegalArgumentException.class,
                () -> new CardDrawnEvent(null, card));
        assertThrows(IllegalArgumentException.class,
                () -> new CardDrawnEvent(player, null));
    }

    @Test
    void turnStartedEventExposesItsFieldsAndType() {
        Player player = player();
        int turnNumber = 3;

        TurnStartedEvent event = new TurnStartedEvent(player, turnNumber);

        assertEquals(GameEventType.TURN_STARTED, event.getType());
        assertSame(player, event.getPlayer());
        assertEquals(turnNumber, event.getTurnNumber());
    }

    @Test
    void turnStartedEventRejectsNullPlayer() {
        assertThrows(IllegalArgumentException.class, () -> new TurnStartedEvent(null, 3));
    }

    private Player player() {
        return TestFixtures.player(BoardSide.NORTH);
    }

    private UnitInstance unit(Player owner, String id) {
        return TestFixtures.unit(owner, id);
    }

    private CardInstance card(Player owner, int id) {
        return TestFixtures.cardDefinition("card-" + id).createInstance(id, owner);
    }
}
