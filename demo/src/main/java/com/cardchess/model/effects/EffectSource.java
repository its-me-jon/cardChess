package com.cardchess.model.effects;

import com.cardchess.model.Player;

/**
 * An object that can be identified as the source of an effect.
 */
public interface EffectSource {
    /**
     * Returns the player associated with this effect source.
     *
     * @return the source player
     */
    Player getSourcePlayer();
}
