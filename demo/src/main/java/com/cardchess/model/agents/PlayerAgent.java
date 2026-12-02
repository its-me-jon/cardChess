package com.cardchess.model.agents;

import com.cardchess.model.GameState;
import com.cardchess.model.Player;
import com.cardchess.model.actions.GameAction;
import java.util.concurrent.CompletableFuture;

/**
 * Selects an action for a player.
 */
@FunctionalInterface
public interface PlayerAgent {
    /**
     * Requests the player's next action.
     *
     * @param gameState the current game state
     * @param player the player choosing an action
     * @return a future completing with the chosen action
     */
    CompletableFuture<GameAction> chooseAction(GameState gameState, Player player);
}
