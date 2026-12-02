package com.cardchess.model;

import com.cardchess.model.actions.GameAction;
import com.cardchess.model.agents.PlayerAgent;
import com.cardchess.model.cards.UnitCardDefinition;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.cards.DeckList;
import com.cardchess.model.movement.MovementPattern;
import com.cardchess.model.movement.MovementRules;
import com.cardchess.model.units.UnitDefinition;
import com.cardchess.model.units.UnitInstance;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Shared deterministic fixtures for core-model tests.
 */
public final class TestFixtures {
    private TestFixtures() {
    }

    public static CardDefinition cardDefinition(String id) {
        return new TestCardDefinition(id);
    }

    public static DeckList deckList() {
        List<CardDefinition> cards = new ArrayList<>();
        for (int index = 0; index < 30; index++) {
            if (index == 0) {
                cards.add(new UnitCardDefinition(
                        "unit-card-0", "unit-card-0", "Unit Card", unitDefinition(10)));
            } else {
                cards.add(cardDefinition("card-" + index));
            }
        }
        return new DeckList(cards);
    }

    public static DeckList deckListWithoutUnitCard() {
        List<CardDefinition> cards = new ArrayList<>();
        for (int index = 0; index < 30; index++) {
            cards.add(cardDefinition("card-" + index));
        }
        return new DeckList(cards);
    }

    public static UnitDefinition unitDefinition(int maxHealth) {
        return unitDefinition(maxHealth, false);
    }

    public static UnitDefinition playerUnitDefinition(int maxHealth) {
        return unitDefinition(maxHealth, true);
    }

    private static UnitDefinition unitDefinition(int maxHealth, boolean isPlayerUnit) {
        return new UnitDefinition(
                "unit-id",
                "unit-identifier",
                "Unit",
                maxHealth,
                isPlayerUnit,
                List.of(),
                List.of(),
                null,
                new MovementRules(MovementPattern.BASIC, 2, false));
    }

    public static Player player(BoardSide side) {
        PlayerAgent agent = (gameState, player) ->
                CompletableFuture.completedFuture(new GameAction() { });
        return new Player(side, deckList(), agent);
    }

    public static Player readyPlayer(BoardSide side) {
        Player player = player(side);
        player.setPlayerUnit(new UnitInstance("leader-" + side, player, playerUnitDefinition(10)));
        return player;
    }

    public static UnitInstance playerUnit(Player owner, String id) {
        return new UnitInstance(id, owner, playerUnitDefinition(10));
    }

    public static UnitInstance unit(Player owner, String id) {
        return new UnitInstance(id, owner, unitDefinition(10));
    }

    private static final class TestCardDefinition extends CardDefinition {
        private TestCardDefinition(String id) {
            super(id, id, id);
        }
    }
}
