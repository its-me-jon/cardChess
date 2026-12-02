package com.cardchess.model.actions;

import java.util.List;

/**
 * The outcome of validating a game action.
 */
public final class ActionValidationResult {
    private final boolean valid;
    private final List<String> errors;

    ActionValidationResult(List<String> errors) {
        if (errors == null || errors.stream().anyMatch(error -> error == null)) {
            throw new IllegalArgumentException("Validation errors must not be null.");
        }
        this.errors = List.copyOf(errors);
        this.valid = this.errors.isEmpty();
    }

    /**
     * Indicates whether validation succeeded.
     *
     * @return {@code true} when there are no validation errors
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Returns the validation errors as an immutable list.
     *
     * @return the validation errors, empty when validation succeeded
     */
    public List<String> getErrors() {
        return errors;
    }
}
