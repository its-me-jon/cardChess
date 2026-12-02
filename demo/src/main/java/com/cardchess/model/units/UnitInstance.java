package com.cardchess.model.units;

import com.cardchess.model.Player;
import com.cardchess.model.Position;
import com.cardchess.model.Board;
import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.targeting.Targetable;

/**
 * A runtime unit that references its definition and owning player.
 *
 * <p>New instances begin off-board. Once placed, their positions can only be
 * changed by the owning {@link Board}.</p>
 */
public final class UnitInstance implements EffectSource, Targetable {
    private final String id;
    private int health;
    private Position position;
    private Board board;
    private final Player owner;
    private final UnitDefinition definition;

    /**
     * Creates an off-board unit at its definition's maximum health.
     *
     * @param id the runtime unit ID
     * @param owner the owning player
     * @param definition the reusable unit definition
     * @throws IllegalArgumentException if an argument is null
     */
    public UnitInstance(String id, Player owner, UnitDefinition definition) {
        if (id == null || owner == null || definition == null) {
            throw new IllegalArgumentException("Unit ID, owner, and definition must not be null.");
        }
        this.id = id;
        this.owner = owner;
        this.definition = definition;
        this.health = definition.getMaxHealth();
    }

    /**
     * Returns the unit's current position.
     *
     * @return its board position, or {@code null} while off-board
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Returns the unit's current health.
     *
     * @return current health
     */
    public int getHealth() {
        return health;
    }

    /**
     * Returns the owning player.
     *
     * @return the owner
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Returns the player whose effects originate from this unit.
     *
     * @return the owning player
     */
    @Override
    public Player getSourcePlayer() {
        return owner;
    }

    /**
     * Returns the reusable unit definition.
     *
     * @return the definition
     */
    public UnitDefinition getDefinition() {
        return definition;
    }

    /**
     * Returns this unit's runtime ID.
     *
     * @return the unit ID
     */
    public String getId() {
        return id;
    }

    /**
     * Checks whether this unit has positive health.
     *
     * @return {@code true} when health is greater than zero
     */
    public boolean isAlive() {
        return health > 0;
    }

    /**
     * Updates the position of a unit already managed by a board.
     *
     * <p>This method is intended for {@link Board} operations. A detached unit
     * can only acquire a position through {@link Board#placeUnit(UnitInstance,
     * com.cardchess.model.Position)}.</p>
     *
     * @param position the non-null destination position
     * @throws IllegalArgumentException if the position is null or outside the board
     * @throws IllegalStateException if this unit is detached or the board does
     *     not already contain it at the requested position
     */
    public void moveTo(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Position must not be null.");
        }
        if (board == null) {
            throw new IllegalStateException("A detached unit must be placed through a Board.");
        }
        if (!board.isWithinBounds(position)) {
            throw new IllegalArgumentException("Position must be within the board.");
        }
        if (board.getUnitAt(position) != this) {
            throw new IllegalStateException("Board-managed units must be moved through their Board.");
        }
        this.position = position;
    }

    /**
     * Associates this unit with a board after the board has placed it.
     *
     * @param board the board containing this unit
     * @param position the position occupied by this unit
     * @throws IllegalArgumentException if either argument is null or the
     *     position is outside the board
     * @throws IllegalStateException if the board does not contain this unit at
     *     the specified position, or this unit is already associated with a board
     */
    public void attachToBoard(Board board, Position position) {
        if (board == null || position == null) {
            throw new IllegalArgumentException("Board and position must not be null.");
        }
        if (!board.isWithinBounds(position)) {
            throw new IllegalArgumentException("Position must be within the board.");
        }
        if (this.board != null || this.position != null || board.getUnitAt(position) != this) {
            throw new IllegalStateException("Board placement must be performed by Board.placeUnit.");
        }
        this.board = board;
        this.position = position;
    }

    /**
     * Clears this unit's position after it has been removed from its board.
     *
     * @throws IllegalStateException if the unit is still present on its board
     */
    public void removeFromBoard() {
        if (board != null && board.containsUnit(this)) {
            throw new IllegalStateException("Board-managed units must be removed through their Board.");
        }
        board = null;
        position = null;
    }
}
