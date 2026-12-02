package com.cardchess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.agents.PlayerAgent;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.cards.CardInstance;
import com.cardchess.model.cards.DeckList;
import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.targeting.Targetable;
import com.cardchess.model.units.UnitInstance;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlayerTest {
    @Test
    void startsWithoutPlayerUnitAndWithEmptyCardPilesAndUnits() {
        Player player = TestFixtures.player(BoardSide.EAST);

        assertNull(player.getPlayerUnit());
        assertTrue(player.getUnits().isEmpty());
        assertTrue(player.getHand().isEmpty());
        assertTrue(player.getDrawPile().isEmpty());
        assertTrue(player.getDiscardPile().isEmpty());
        assertEquals(BoardSide.EAST, player.getBoardSide());
    }

    @Test
    void rejectsMissingConstructorArguments() {
        DeckList deckList = TestFixtures.deckList();
        PlayerAgent agent = TestFixtures.player(BoardSide.NORTH).getAgent();

        assertThrows(IllegalArgumentException.class, () -> new Player(null, deckList, agent));
        assertThrows(IllegalArgumentException.class, () -> new Player(BoardSide.NORTH, null, agent));
        assertThrows(IllegalArgumentException.class, () -> new Player(BoardSide.NORTH, deckList, null));
    }

    @Test
    void playerIsAnEffectSourceAndTarget() {
        Player player = TestFixtures.player(BoardSide.NORTH);

        assertSame(player, ((EffectSource) player).getSourcePlayer());
        assertTrue(player instanceof Targetable);
    }

    @Test
    void assignsAndRegistersAnOwnedPlayerUnitOnce() {
        Player player = TestFixtures.player(BoardSide.NORTH);
        UnitInstance playerUnit = TestFixtures.playerUnit(player, "leader");

        player.setPlayerUnit(playerUnit);

        assertSame(playerUnit, player.getPlayerUnit());
        assertEquals(List.of(playerUnit), player.getUnits());
    }

    @Test
    void rejectsInvalidPlayerUnitAssignments() {
        Player player = TestFixtures.player(BoardSide.NORTH);
        Player other = TestFixtures.player(BoardSide.SOUTH);
        UnitInstance foreignUnit = TestFixtures.playerUnit(other, "foreign");
        UnitInstance regularUnit = TestFixtures.unit(player, "regular");

        assertThrows(IllegalArgumentException.class, () -> player.setPlayerUnit(null));
        assertThrows(IllegalArgumentException.class, () -> player.setPlayerUnit(foreignUnit));
        assertThrows(IllegalArgumentException.class, () -> player.setPlayerUnit(regularUnit));

        UnitInstance leader = TestFixtures.playerUnit(player, "leader");
        player.setPlayerUnit(leader);
        assertThrows(IllegalStateException.class, () -> player.setPlayerUnit(leader));
    }

    @Test
    void doesNotRegisterAPlayerUnitTwiceWhenItWasRegisteredFirst() {
        Player player = TestFixtures.player(BoardSide.NORTH);
        UnitInstance playerUnit = TestFixtures.playerUnit(player, "leader");
        player.registerUnit(playerUnit);

        player.setPlayerUnit(playerUnit);

        assertEquals(List.of(playerUnit), player.getUnits());
    }

    @Test
    void registersOwnedUnitsAndRejectsNullForeignOrDuplicateUnits() {
        Player player = TestFixtures.player(BoardSide.NORTH);
        Player other = TestFixtures.player(BoardSide.SOUTH);
        UnitInstance unit = TestFixtures.unit(player, "unit");

        assertThrows(IllegalArgumentException.class, () -> player.registerUnit(null));
        assertThrows(IllegalArgumentException.class,
                () -> player.registerUnit(TestFixtures.unit(other, "foreign")));
        player.registerUnit(unit);
        assertThrows(IllegalStateException.class, () -> player.registerUnit(unit));
        assertEquals(List.of(unit), player.getUnits());
    }

    @Test
    void loadsDrawPileInTopFirstOrderAndReturnsReadOnlyCollections() {
        Player player = TestFixtures.player(BoardSide.WEST);
        CardDefinition definition = TestFixtures.cardDefinition("draw");
        List<CardInstance> cards = new ArrayList<>();
        for (int index = 0; index < 3; index++) {
            cards.add(definition.createInstance(index, player));
        }

        player.loadDrawPile(cards);
        cards.clear();

        assertEquals(3, player.getDrawPile().size());
        assertThrows(UnsupportedOperationException.class, () -> player.getDrawPile().clear());
        assertThrows(IllegalArgumentException.class, () -> player.loadDrawPile(null));
        assertThrows(IllegalArgumentException.class,
                () -> player.loadDrawPile(List.of(definition.createInstance(4, TestFixtures.player(BoardSide.EAST)))));
    }

    @Test
    void drawsFromIndexZeroAndHonorsZeroNegativeAndHandLimitCases() {
        Player player = TestFixtures.player(BoardSide.WEST);
        CardDefinition definition = TestFixtures.cardDefinition("draw");
        List<CardInstance> cards = new ArrayList<>();
        for (int index = 0; index < 12; index++) {
            cards.add(definition.createInstance(index, player));
        }
        player.loadDrawPile(cards);

        assertTrue(player.drawCards(0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> player.drawCards(-1));
        List<CardInstance> drawn = player.drawCards(12);

        assertEquals(cards.subList(0, 10), drawn);
        assertEquals(10, player.getHand().size());
        assertEquals(cards.subList(10, 12), player.getDrawPile());
        assertTrue(player.drawCards(5).isEmpty());
        assertEquals(10, player.getHand().size());
    }

    @Test
    void stopsDrawingWhenTheDrawPileIsEmpty() {
        Player player = TestFixtures.player(BoardSide.WEST);
        CardDefinition definition = TestFixtures.cardDefinition("short-pile");
        List<CardInstance> cards = List.of(
                definition.createInstance(1, player),
                definition.createInstance(2, player));
        player.loadDrawPile(cards);

        assertEquals(cards, player.drawCards(5));
        assertTrue(player.getDrawPile().isEmpty());
        assertTrue(player.drawCards(1).isEmpty());
    }
}
