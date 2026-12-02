package com.cardchess.data;

import java.util.List;

/**
 * Reports whether a game-data conversion operation succeeded.
 */
public final class GameDataConversionResult {
    private final boolean successful;
    private final List<String> errors;

    GameDataConversionResult(boolean successful, List<String> errors) {
        this.successful = successful;
        this.errors = List.copyOf(errors);
    }

    /**
     * Returns whether the operation succeeded.
     *
     * @return {@code true} when successful
     */
    public boolean isSuccessful() {
        return successful;
    }

    /**
     * Returns immutable error messages.
     *
     * @return errors reported by the operation
     */
    public List<String> getErrors() {
        return errors;
    }
}
