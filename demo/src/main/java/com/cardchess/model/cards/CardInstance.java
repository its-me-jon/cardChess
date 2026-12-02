package com.cardchess.model.cards;

import com.cardchess.model.Player;
import com.cardchess.model.targeting.Targetable;

/**
 * A runtime card that retains its definition and owning player.
 */
public final class CardInstance implements Targetable {
    private final int id;
    private final CardDefinition definition;
    private final Player owner;

    /**
     * Creates an owned runtime card instance.
     *
     * @param id the runtime instance ID
     * @param definition the reusable card definition
     * @param owner the player who owns the card
     * @throws IllegalArgumentException if the definition or owner is null
     */
    public CardInstance(int id, CardDefinition definition, Player owner) {
        if (definition == null || owner == null) {
            throw new IllegalArgumentException("Card definition and owner must not be null.");
        }
        this.id = id;
        this.definition = definition;
        this.owner = owner;
    }

    /**
     * Returns the definition referenced by this instance.
     *
     * @return the card definition
     */
    public CardDefinition getDefinition() {
        return definition;
    }

    /**
     * Returns the player who owns this instance.
     *
     * @return the owner
     */
    public Player getOwner() {
        return owner;
    }
}
