package com.cardchess.model.status;

import java.util.List;

/**
 * Contract for objects that may hold status-effect instances.
 *
 * <p>Implementations are deferred until status-effect instance storage and
 * lifecycle rules are defined.</p>
 */
public interface StatusEffectHolder {
    /**
     * Adds a status effect to this holder.
     *
     * @param statusEffect the status effect to add
     */
    void addStatusEffect(StatusEffectInstance statusEffect);

    /**
     * Removes a status effect from this holder.
     *
     * @param statusEffect the status effect to remove
     */
    void removeStatusEffect(StatusEffectInstance statusEffect);

    /**
     * Returns the status effects held by this object.
     *
     * @return the held status effects
     */
    List<StatusEffectInstance> getStatusEffects();
}
