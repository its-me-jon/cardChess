package com.cardchess.model;

/**
 * Common identifying information for reusable game definitions.
 */
public interface GameDefinition {
    /**
     * Returns the stable data identifier for this definition.
     *
     * @return the definition ID
     */
    String getId();

    /**
     * Returns the machine-readable identifier for this definition.
     *
     * @return the definition identifier
     */
    String getIdentifier();

    /**
     * Returns the user-facing name for this definition.
     *
     * @return the display name
     */
    String getDisplayName();
}
