
package com.cardchess.model;

import com.cardchess.data.GameData;
import com.cardchess.model.agents.PlayerAgent;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.cards.CardInstance;
import com.cardchess.model.cards.DeckList;
import com.cardchess.model.units.UnitDefinition;
import com.cardchess.model.units.UnitInstance;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Creates a fully initialized game, including players, decks,
 * opening hands, board positions, and starting player.
 *
 * <p>This class does not start the first turn or publish events.</p>
 */
public final class GameInitializer {
    private static final int BOARD_SIZE = 9;
    private static final int DECK_SIZE = 30;
    private static final int OPENING_HAND_SIZE = 5;

    private static final List<BoardSide> CLOCKWISE_SIDES =
            List.of(BoardSide.NORTH, BoardSide.EAST, BoardSide.SOUTH, BoardSide.WEST);

    private final GameData gameData;
    private final RandomGenerator random;

    /**
     * Creates a game initializer.
     *
     * @param gameData the loaded game definitions
     * @param random the random generator used for setup
     */
    public GameInitializer(GameData gameData, RandomGenerator random) {
        if (gameData == null || random == null) {
            throw new IllegalArgumentException("Game data and random generator must not be null.");
        }

        this.gameData = gameData;
        this.random = random;
    }

    /**
     * Initializes a game for two to four players.
     *
     * @param agents the agents controlling each player
     * @return the initialized game state
     */
    public GameState initialize(List<PlayerAgent> agents) {
        validateAgents(agents);

        List<CardDefinition> cardDefinitions =
                List.copyOf(gameData.getCardDefinitions());

        if (cardDefinitions.isEmpty()) {
            throw new IllegalStateException("Game data must contain card definitions.");
        }

        UnitDefinition playerUnitDefinition = findPlayerUnitDefinition();
        List<BoardSide> assignedSides = assignSides(agents.size());

        int startingPlayerIndex = random.nextInt(agents.size());
        List<Player> players = new ArrayList<>(agents.size());

        int nextCardId = 1;
        int nextUnitId = 1;

        Board board = new Board(BOARD_SIZE, BOARD_SIZE);

        for (int i = 0; i < agents.size(); i++) {
            BoardSide side = assignedSides.get(i);

            List<CardDefinition> deckDefinitions = new ArrayList<>(DECK_SIZE);
            for (int j = 0; j < DECK_SIZE; j++) {
                deckDefinitions.add(
                        cardDefinitions.get(random.nextInt(cardDefinitions.size())));
            }

            DeckList deckList = new DeckList(deckDefinitions);
            Player player = new Player(side, deckList, agents.get(i));

            List<CardInstance> cardInstances = new ArrayList<>(DECK_SIZE);
            for (CardDefinition definition : deckDefinitions) {
                cardInstances.add(definition.createInstance(nextCardId++, player));
            }

            player.loadDrawPile(cardInstances);

            UnitInstance playerUnit = new UnitInstance(
                    "unit-" + nextUnitId++,
                    player,
                    playerUnitDefinition);

            player.setPlayerUnit(playerUnit);
            board.placeUnit(playerUnit, playerUnitPosition(side));

            player.drawCards(OPENING_HAND_SIZE);

            players.add(player);
        }

        Player startingPlayer = players.get(startingPlayerIndex);

        players = orderClockwise(players, startingPlayer);

        return new GameState(board, players, startingPlayer);
    }

    private void validateAgents(List<PlayerAgent> agents) {
        if (agents == null || agents.size() < 2 || agents.size() > 4) {
            throw new IllegalArgumentException(
                    "A game requires two to four player agents.");
        }

        if (agents.stream().anyMatch(agent -> agent == null)) {
            throw new IllegalArgumentException(
                    "Player agents must not contain null.");
        }
    }

    private UnitDefinition findPlayerUnitDefinition() {
        List<UnitDefinition> playerUnitDefinitions = gameData.getUnitDefinitions()
                .stream()
                .filter(UnitDefinition::isPlayerUnit)
                .toList();

        if (playerUnitDefinitions.size() != 1) {
            throw new IllegalStateException(
                    "Game data must contain exactly one Player Unit definition.");
        }

        return playerUnitDefinitions.get(0);
    }

    private List<BoardSide> assignSides(int playerCount) {
        List<BoardSide> availableSides =
                new ArrayList<>(CLOCKWISE_SIDES);

        if (playerCount == 2) {
            boolean useNorthSouthPair = random.nextBoolean();

            List<BoardSide> pair = useNorthSouthPair
                    ? new ArrayList<>(List.of(BoardSide.NORTH, BoardSide.SOUTH))
                    : new ArrayList<>(List.of(BoardSide.EAST, BoardSide.WEST));

            if (random.nextBoolean()) {
                Collections.reverse(pair);
            }

            return pair;
        }

        // Fisher-Yates shuffle using the injected random generator.
        for (int i = availableSides.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            BoardSide temporary = availableSides.get(i);
            availableSides.set(i, availableSides.get(j));
            availableSides.set(j, temporary);
        }

        return new ArrayList<>(availableSides.subList(0, playerCount));
    }


    private List<Player> orderClockwise(
            List<Player> players,
            Player startingPlayer) {

        List<Player> orderedPlayers = new ArrayList<>(players.size());

        int startingSideIndex =
                CLOCKWISE_SIDES.indexOf(startingPlayer.getBoardSide());

        for (int i = 0; i < CLOCKWISE_SIDES.size(); i++) {
            BoardSide expectedSide =
                    CLOCKWISE_SIDES.get((startingSideIndex + i) % CLOCKWISE_SIDES.size());

            for (Player player : players) {
                if (player.getBoardSide() == expectedSide) {
                    orderedPlayers.add(player);
                    break;
                }
            }
        }

        return orderedPlayers;
    }

    private Position playerUnitPosition(BoardSide side) {
        return switch (side) {
            case NORTH -> new Position(1, 4);
            case EAST -> new Position(4, 7);
            case SOUTH -> new Position(7, 4);
            case WEST -> new Position(4, 1);
        };
    }
}
