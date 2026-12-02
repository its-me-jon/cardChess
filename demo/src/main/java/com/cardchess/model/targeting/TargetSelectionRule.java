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

    /**
     * Creates a configured target-selection rule.
     *
     * @param targetSpecification target category
     * @param selectionMethod how matching targets are selected
     * @param selectionPattern which matching targets are included
     * @param unitTypeIdentifiers unit identifiers used by type-specific rules
     * @throws IllegalArgumentException if a required value or list item is null
     */
    public TargetSelectionRule(
            TargetSpecification targetSpecification,
            TargetSelectionMethod selectionMethod,
            TargetSelectionPattern selectionPattern,
            List<String> unitTypeIdentifiers) {
        if (targetSpecification == null || selectionMethod == null || selectionPattern == null
                || unitTypeIdentifiers == null || unitTypeIdentifiers.stream().anyMatch(value -> value == null)) {
            throw new IllegalArgumentException("Target-selection rule data must not be null.");
        }
        this.targetSpecification = targetSpecification;
        this.selectionMethod = selectionMethod;
        this.selectionPattern = selectionPattern;
        this.unitTypeIdentifiers = List.copyOf(unitTypeIdentifiers);
    }

    /**
     * Returns the target category.
     *
     * @return target specification
     */
    public TargetSpecification getTargetSpecification() {
        return targetSpecification;
    }

    /**
     * Returns how matching targets are selected.
     *
     * @return selection method
     */
    public TargetSelectionMethod getSelectionMethod() {
        return selectionMethod;
    }

    /**
     * Returns which matching targets are included.
     *
     * @return selection pattern
     */
    public TargetSelectionPattern getSelectionPattern() {
        return selectionPattern;
    }

    /**
     * Returns the unit identifiers used by type-specific rules.
     *
     * @return immutable unit identifier list
     */
    public List<String> getUnitTypeIdentifiers() {
        return unitTypeIdentifiers;
    }
}
