package com.cardchess.model.actions;

import com.cardchess.model.GameState;
import com.cardchess.model.Player;
import com.cardchess.model.units.UnitInstance;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates player-submitted game actions.
 *
 * <p>This initial implementation validates {@link EndTurnAction} only.</p>
 */
public final class ActionValidator {
    /**
     * Validates an action for a player against the current game state.
     *
     * @param action the action to validate
     * @param player the player submitting the action
     * @param gameState the current game state
     * @return the validation outcome
     * @throws IllegalArgumentException if any argument is {@code null}
     */
    public ActionValidationResult validate(GameAction action, Player player, GameState gameState) {
        if (action == null || player == null || gameState == null) {
            throw new IllegalArgumentException("Action, player, and game state must not be null.");
        }

        List<String> errors = new ArrayList<>();
        if (!(action instanceof EndTurnAction)) {
            errors.add("This action is not supported by the validator.");
            return new ActionValidationResult(errors);
        }

        if (gameState.getCurrentPlayer() != player) {
            errors.add("Only the current player may end their turn.");
        }

        UnitInstance playerUnit = player.getPlayerUnit();
        if (playerUnit == null) {
            errors.add("The player must have an assigned Player Unit to end their turn.");
        } else if (!playerUnit.isAlive()) {
            errors.add("The player's Player Unit must be alive to end their turn.");
        }

        return new ActionValidationResult(errors);
    }
}
