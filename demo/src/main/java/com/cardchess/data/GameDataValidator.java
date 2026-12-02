package com.cardchess.data;

import java.nio.file.Path;
import java.util.List;

public final class GameDataValidator {
    public GameDataValidationResult validateWorkbooks(Path workbookDirectory) {
        return new GameDataValidationResult(List.of("Workbook validation is not implemented."));
    }
}
