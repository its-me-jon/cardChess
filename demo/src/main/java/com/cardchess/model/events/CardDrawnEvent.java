package com.cardchess.model.events;

import com.cardchess.model.Player;
import com.cardchess.model.cards.CardInstance;

/**
 * An event describing a card drawn by a player.
 */
public final class CardDrawnEvent implements GameEvent {
    private final Player player;
    private final CardInstance card;

    /**
     * Creates a card-drawn event.
     *
     * @param player the player who drew the card
     * @param card the drawn card
     * @throws IllegalArgumentException if the player or card is null
     */
    public CardDrawnEvent(Player player, CardInstance card) {
        if (player == null || card == null) {
            throw new IllegalArgumentException("Player and card must not be null.");
        }
        this.player = player;
        this.card = card;
    }

    /**
     * Returns the player who drew the card.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the drawn card.
     *
     * @return the card
     */
    public CardInstance getCard() {
        return card;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameEventType getType() {
        return GameEventType.CARD_DRAWN;
    }
}
