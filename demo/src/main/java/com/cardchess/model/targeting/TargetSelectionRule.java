package com.cardchess.model.targeting;

import java.util.List;

/**
 * Structural target-selection rule type.
 *
 * <p>The existing no-argument structural construction is retained; target
 * selection and validation are deferred.</p>
 */
public final class TargetSelectionRule {
    private TargetSpecification targetSpecification;
    private TargetSelectionMethod selectionMethod;
    private TargetSelectionPattern selectionPattern;
    private List<String> unitTypeIdentifiers;

    /**
     * Creates an unconfigured structural target-selection rule.
     */
    public TargetSelectionRule() {
    }
}
