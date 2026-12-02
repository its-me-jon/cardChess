package com.cardchess.data;

import java.util.List;

public final class GameDataValidationResult {
    private final List<String> errors;

    GameDataValidationResult(List<String> errors) {
        this.errors = List.copyOf(errors);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public List<String> getErrors() {
        return errors;
    }
}
