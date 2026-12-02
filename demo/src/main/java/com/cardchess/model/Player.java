package com.cardchess.model;

import com.cardchess.model.agents.PlayerAgent;
import com.cardchess.model.cards.CardInstance;
import com.cardchess.model.cards.DeckList;
import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.targeting.Targetable;
import com.cardchess.model.units.UnitInstance;
import java.util.ArrayList;
import java.util.List;

/**
 * A participant's state, including its units and card piles.
 *
 * <p>A player is ready for a {@link GameState} only after its Player Unit has
 * been assigned with {@link #setPlayerUnit(UnitInstance)}.</p>
 */
public final class Player implements EffectSource, Targetable {
    private static final int HAND_LIMIT = 10;

    private final BoardSide boardSide;
    private UnitInstance playerUnit;
    private final DeckList deckList;
    private final List<CardInstance> hand = new ArrayList<>();
    private final List<CardInstance> drawPile = new ArrayList<>();
    private final List<CardInstance> discardPile = new ArrayList<>();
    private final List<UnitInstance> units = new ArrayList<>();
    private final PlayerAgent agent;

    /**
     * Creates a player before its Player Unit is constructed and assigned.
     *
     * @param boardSide the player's assigned board edge
     * @param deckList the player's 30-definition deck list
     * @param agent the decision-making agent
     * @throws IllegalArgumentException if any argument is {@code null}
     */
    public Player(BoardSide boardSide, DeckList deckList, PlayerAgent agent) {
        if (boardSide == null || deckList == null || agent == null) {
            throw new IllegalArgumentException("Board side, deck list, and agent must not be null.");
        }
        this.boardSide = boardSide;
        this.deckList = deckList;
        this.agent = agent;
    }

    /**
     * Returns this player's assigned board edge.
     *
     * @return the board side
     */
    public BoardSide getBoardSide() {
        return boardSide;
    }

    /**
     * Returns this player's Player Unit.
     *
     * @return the assigned Player Unit, or {@code null} before assignment
     */
    public UnitInstance getPlayerUnit() {
        return playerUnit;
    }

    /**
     * Returns this player's deck definition list.
     *
     * @return the deck list
     */
    public DeckList getDeckList() {
        return deckList;
    }

    /**
     * Returns a read-only snapshot of this player's hand.
     *
     * @return the cards currently in hand
     */
    public List<CardInstance> getHand() {
        return List.copyOf(hand);
    }

    /**
     * Returns a read-only snapshot of this player's draw pile.
     *
     * @return the draw pile, with its top card at index zero
     */
    public List<CardInstance> getDrawPile() {
        return List.copyOf(drawPile);
    }

    /**
     * Returns a read-only snapshot of this player's discard pile.
     *
     * @return the cards in the discard pile
     */
    public List<CardInstance> getDiscardPile() {
        return List.copyOf(discardPile);
    }

    /**
     * Returns a read-only snapshot of this player's registered units.
     *
     * @return the registered units
     */
    public List<UnitInstance> getUnits() {
        return List.copyOf(units);
    }

    /**
     * Returns the agent controlling this player.
     *
     * @return the player agent
     */
    public PlayerAgent getAgent() {
        return agent;
    }

    /**
     * Returns the player that is the source of its own effects.
     *
     * @return this player
     */
    @Override
    public Player getSourcePlayer() {
        return this;
    }

    /**
     * Assigns this player's Player Unit once and registers it in the unit list.
     *
     * @param playerUnit the unit to assign
     * @throws IllegalArgumentException if the unit is {@code null} or owned by
     *     another player, or its definition is not marked as a Player Unit
     * @throws IllegalStateException if a Player Unit has already been assigned
     */
    public void setPlayerUnit(UnitInstance playerUnit) {
        if (playerUnit == null) {
            throw new IllegalArgumentException("Player Unit must not be null.");
        }
        if (this.playerUnit != null) {
            throw new IllegalStateException("A Player Unit has already been assigned.");
        }
        if (playerUnit.getOwner() != this) {
            throw new IllegalArgumentException("Player Unit must be owned by this player.");
        }
        if (!playerUnit.getDefinition().isPlayerUnit()) {
            throw new IllegalArgumentException("Player Unit must use a Player Unit definition.");
        }
        if (!containsUnit(playerUnit)) {
            units.add(playerUnit);
        }
        this.playerUnit = playerUnit;
    }

    /**
     * Registers another unit owned by this player.
     *
     * @param unit the unit to register
     * @throws IllegalArgumentException if the unit is null or owned by another player
     * @throws IllegalStateException if the unit is already registered
     */
    public void registerUnit(UnitInstance unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit must not be null.");
        }
        if (containsUnit(unit)) {
            throw new IllegalStateException("Unit is already registered.");
        }
        if (unit.getOwner() != this) {
            throw new IllegalArgumentException("Unit must be owned by this player.");
        }
        units.add(unit);
    }

    /**
     * Replaces the draw pile during initial setup.
     *
     * @param cards the draw pile in draw order, with the top card first
     * @throws IllegalArgumentException if the list or a card is null, or a card
     *     is owned by another player
     */
    public void loadDrawPile(List<CardInstance> cards) {
        if (cards == null || cards.stream().anyMatch(card -> card == null || card.getOwner() != this)) {
            throw new IllegalArgumentException("Draw pile cards must be non-null and owned by this player.");
        }
        drawPile.clear();
        drawPile.addAll(cards);
    }

    /**
     * Draws cards from the top of the draw pile until the requested amount,
     * hand limit, or pile contents are exhausted.
     *
     * @param amount the requested number of cards
     * @return an immutable list of cards drawn
     * @throws IllegalArgumentException if {@code amount} is negative
     */
    public List<CardInstance> drawCards(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Draw amount must not be negative.");
        }
        List<CardInstance> drawn = new ArrayList<>();
        while (drawn.size() < amount && hand.size() < HAND_LIMIT && !drawPile.isEmpty()) {
            CardInstance card = drawPile.remove(0);
            hand.add(card);
            drawn.add(card);
        }
        return List.copyOf(drawn);
    }

    private boolean containsUnit(UnitInstance candidate) {
        for (UnitInstance unit : units) {
            if (unit == candidate) {
                return true;
            }
        }
        return false;
    }
}
