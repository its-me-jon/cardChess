
package com.cardchess.model.cards;

import java.util.List;

/**
 * An immutable list of exactly thirty card definitions for a player's deck.
 */
public final class DeckList {
    private static final int REQUIRED_SIZE = 30;
    private final List<CardDefinition> cards;

    /**
     * Creates a deck list from exactly thirty non-null definitions.
     *
     * @param cards the card definitions
     * @throws IllegalArgumentException if the list is null, has the wrong size,
     *     or contains null
     */
    public DeckList(List<CardDefinition> cards) {
        if (cards == null || cards.size() != REQUIRED_SIZE || cards.stream().anyMatch(card -> card == null)) {
            throw new IllegalArgumentException("A deck list must contain exactly 30 non-null card definitions.");
        }

        this.cards = List.copyOf(cards);
    }

    /**
     * Returns the card definitions as an immutable list.
     *
     * @return the thirty card definitions
     */
    public List<CardDefinition> getCards() {
        return cards;
    }
}
