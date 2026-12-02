package com.cardchess.model.cards;

import com.cardchess.model.GameDefinition;
import com.cardchess.model.Player;

/**
 * Reusable card data from which owned runtime card instances are created.
 */
public abstract class CardDefinition implements GameDefinition {
    private final String id;
    private final String identifier;
    private final String displayName;

    /**
     * Creates a definition with stable identifying information.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @throws IllegalArgumentException if any value is null
     */
    protected CardDefinition(String id, String identifier, String displayName) {
        if (id == null || identifier == null || displayName == null) {
            throw new IllegalArgumentException("Card definition identifiers and name must not be null.");
        }
        this.id = id;
        this.identifier = identifier;
        this.displayName = displayName;
    }

    /**
     * Creates a runtime card instance owned by the specified player.
     *
     * @param id the unique runtime instance ID
     * @param owner the player who owns the instance
     * @return a new card instance referencing this definition
     * @throws IllegalArgumentException if the owner is null
     */
    public CardInstance createInstance(int id, Player owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Card owner must not be null.");
        }
        return new CardInstance(id, this, owner);
    }

    /**
     * Returns this definition's ID.
     *
     * @return the definition ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns this definition's machine-readable identifier.
     *
     * @return the identifier
     */
    @Override
    public String getIdentifier() {
        return identifier;
    }

    /**
     * Returns this definition's display name.
     *
     * @return the display name
     */
    @Override
    public String getDisplayName() {
        return displayName;
    }
}
