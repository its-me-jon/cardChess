package com.cardchess.model.events;

import com.cardchess.model.Player;
import com.cardchess.model.cards.CardInstance;

/**
 * An event describing a card played by a player.
 */
public final class CardPlayedEvent implements GameEvent {
    private final Player player;
    private final CardInstance card;

    /**
     * Creates a card-played event.
     *
     * @param player the player who played the card
     * @param card the played card
     * @throws IllegalArgumentException if the player or card is null
     */
    public CardPlayedEvent(Player player, CardInstance card) {
        if (player == null || card == null) {
            throw new IllegalArgumentException("Player and card must not be null.");
        }
        this.player = player;
        this.card = card;
    }

    /**
     * Returns the player who played the card.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the played card.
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
        return GameEventType.CARD_PLAYED;
    }
}
