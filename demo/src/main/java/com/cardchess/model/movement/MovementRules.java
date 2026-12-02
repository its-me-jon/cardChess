package com.cardchess.model.movement;

/**
 * Immutable base movement data for a unit definition.
 */
public final class MovementRules {
    private final MovementPattern movementPattern;
    private final int maxDistance;
    private final boolean canJumpOverOccupiedSpaces;

    /**
     * Creates base movement data.
     *
     * @param movementPattern the movement pattern
     * @param maxDistance the maximum movement distance
     * @param canJumpOverOccupiedSpaces whether occupied intermediate spaces may be crossed
     * @throws IllegalArgumentException if the movement pattern is null
     */
    public MovementRules(
            MovementPattern movementPattern, int maxDistance, boolean canJumpOverOccupiedSpaces) {
        if (movementPattern == null) {
            throw new IllegalArgumentException("Movement pattern must not be null.");
        }
        this.movementPattern = movementPattern;
        this.maxDistance = maxDistance;
        this.canJumpOverOccupiedSpaces = canJumpOverOccupiedSpaces;
    }

    /**
     * Returns the configured movement pattern.
     *
     * @return the movement pattern
     */
    public MovementPattern getMovementPattern() {
        return movementPattern;
    }

    /**
     * Returns the configured maximum movement distance.
     *
     * @return maximum distance
     */
    public int getMaxDistance() {
        return maxDistance;
    }

    /**
     * Indicates whether movement may cross occupied intermediate spaces.
     *
     * @return {@code true} when occupied spaces may be crossed
     */
    public boolean canJumpOverOccupiedSpaces() {
        return canJumpOverOccupiedSpaces;
    }
}
