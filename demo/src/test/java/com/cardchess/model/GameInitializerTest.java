
package com.cardchess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.data.GameData;
import com.cardchess.data.GameDataLoader;
import com.cardchess.model.agents.PlayerAgent;
import com.cardchess.model.cards.CardInstance;
import com.cardchess.model.units.UnitInstance;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameInitializerTest {
    private GameData gameData;

    @BeforeEach
    void loadGameData() throws IOException {
        gameData = new GameDataLoader().load();
    }

    @Test
    void initializesTwoPlayersOnOppositeSides() {
        GameState state = initialize(2, 1);

        assertEquals(2, state.getPlayers().size());

        BoardSide first = state.getPlayers().get(0).getBoardSide();
        BoardSide second = state.getPlayers().get(1).getBoardSide();

        assertTrue(
                (first == BoardSide.NORTH && second == BoardSide.SOUTH)
                || (first == BoardSide.SOUTH && second == BoardSide.NORTH)
                || (first == BoardSide.EAST && second == BoardSide.WEST)
                || (first == BoardSide.WEST && second == BoardSide.EAST));
    }

    @Test
    void initializesThreeAndFourPlayersOnDistinctSides() {
        GameState threePlayerState = initialize(3, 2);
        GameState fourPlayerState = initialize(4, 3);

        assertEquals(3, threePlayerState.getPlayers().size());
        assertEquals(3, threePlayerState.getPlayers().stream()
                .map(Player::getBoardSide)
                .distinct()
                .count());

        assertEquals(4, fourPlayerState.getPlayers().size());
        assertEquals(4, fourPlayerState.getPlayers().stream()
                .map(Player::getBoardSide)
                .distinct()
                .count());
    }

    @Test
    void initializesBoardPlayerUnitsAndOpeningHands() {
        GameState state = initialize(4, 4);

        assertEquals(9, state.getBoard().getRows());
        assertEquals(9, state.getBoard().getColumns());

        Set<String> unitIds = new HashSet<>();

        for (Player player : state.getPlayers()) {
            UnitInstance playerUnit = player.getPlayerUnit();

            assertNotNull(playerUnit);
            assertSame(player, playerUnit.getOwner());
            assertTrue(playerUnit.getDefinition().isPlayerUnit());
            assertTrue(playerUnit.isAlive());
            assertTrue(unitIds.add(playerUnit.getId()));

            assertEquals(playerUnit, state.getBoard().getUnitAt(
                    expectedPosition(player.getBoardSide())));

            assertEquals(1, player.getUnits().size());
            assertEquals(5, player.getHand().size());
            assertEquals(25, player.getDrawPile().size());
            assertTrue(player.getDiscardPile().isEmpty());

            assertEquals(30,
                    player.getHand().size() + player.getDrawPile().size());
        }

        assertEquals(4, unitIds.size());
    }

    @Test
    void createsDistinctOwnedCardInstancesForEveryDeck() {
        GameState state = initialize(4, 5);

        Set<CardInstance> allCards = new HashSet<>();

        for (Player player : state.getPlayers()) {
            List<CardInstance> cards = new ArrayList<>(player.getHand());
            cards.addAll(player.getDrawPile());

            assertEquals(30, cards.size());

            for (CardInstance card : cards) {
                assertSame(player, card.getOwner());
                assertTrue(allCards.add(card));
            }
        }

        assertEquals(120, allCards.size());
    }

    @Test
    void playerListBeginsWithStartingPlayerAndFollowsClockwiseOrder() {
        GameState state = initialize(4, 6);

        assertSame(state.getCurrentPlayer(), state.getPlayers().get(0));
        assertEquals(
                1,
                state.getTurnNumber());

        List<BoardSide> expectedOrder = List.of(
                BoardSide.NORTH,
                BoardSide.EAST,
                BoardSide.SOUTH,
                BoardSide.WEST);

        int startingIndex = expectedOrder.indexOf(
                state.getCurrentPlayer().getBoardSide());

        for (int i = 0; i < state.getPlayers().size(); i++) {
            BoardSide expectedSide = expectedOrder.get(
                    (startingIndex + i) % expectedOrder.size());

            assertEquals(expectedSide,
                    state.getPlayers().get(i).getBoardSide());
        }
    }

    @Test
    void rejectsInvalidPlayerCountsAndNullAgents() {
        GameInitializer initializer = initializer(7);

        assertThrows(IllegalArgumentException.class,
                () -> initializer.initialize(List.of(agent())));

        assertThrows(IllegalArgumentException.class,
                () -> initializer.initialize(List.of(
                        agent(), agent(), agent(), agent(), agent())));

        assertThrows(IllegalArgumentException.class,
                () -> initializer.initialize(null));

        assertThrows(IllegalArgumentException.class,
                () -> initializer.initialize(
                        java.util.Arrays.asList(agent(), null)));
    }

    @Test
    void createsReproducibleSetupWithSameSeed() {
        GameState first = initialize(4, 12345);
        GameState second = initialize(4, 12345);

        assertEquals(
                first.getPlayers().stream()
                        .map(Player::getBoardSide).toList(),
                second.getPlayers().stream()
                        .map(Player::getBoardSide).toList());

        assertEquals(
                first.getCurrentPlayer().getBoardSide(),
                second.getCurrentPlayer().getBoardSide());

        for (int i = 0; i < first.getPlayers().size(); i++) {
            assertEquals(
                    first.getPlayers().get(i).getHand().stream()
                            .map(card -> card.getDefinition().getIdentifier()).toList(),
                    second.getPlayers().get(i).getHand().stream()
                            .map(card -> card.getDefinition().getIdentifier()).toList());
        }
    }

    private GameState initialize(int playerCount, long seed) {
        return initializer(seed).initialize(
                java.util.Collections.nCopies(playerCount, agent()));
    }

    private GameInitializer initializer(long seed) {
        return new GameInitializer(gameData, new java.util.Random(seed));
    }

    private static PlayerAgent agent() {
        return (gameState, player) ->
                CompletableFuture.completedFuture(null);
    }

    private static Position expectedPosition(BoardSide side) {
        return switch (side) {
            case NORTH -> new Position(1, 4);
            case EAST -> new Position(4, 7);
            case SOUTH -> new Position(7, 4);
            case WEST -> new Position(4, 1);
        };
    }
}
