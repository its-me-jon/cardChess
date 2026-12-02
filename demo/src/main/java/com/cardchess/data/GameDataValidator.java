package com.cardchess.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ooxml.POIXMLException;

public final class GameDataValidator {
    private final ExcelWorkbookHeaderReader headerReader = new ExcelWorkbookHeaderReader();
    private final GameDataSemanticValidator semanticValidator = new GameDataSemanticValidator();
    private final GameDataJsonValidator jsonValidator = new GameDataJsonValidator();

    public GameDataValidationResult validateWorkbooks(Path workbookDirectory) {
        Objects.requireNonNull(workbookDirectory, "workbookDirectory");
        GameDataValidationResult structureResult = validateStructure(workbookDirectory);
        if (!structureResult.isValid()) {
            return structureResult;
        }
        return semanticValidator.validate(workbookDirectory);
    }

    /**
     * Validates generated JSON files and their manifest.
     *
     * @param jsonDirectory directory containing a converted dataset
     * @return validation result
     */
    public GameDataValidationResult validateJson(Path jsonDirectory) {
        Objects.requireNonNull(jsonDirectory, "jsonDirectory");
        return jsonValidator.validate(jsonDirectory);
    }

    GameDataValidationResult validateStructure(Path workbookDirectory) {
        List<String> errors = new ArrayList<>();

        for (GameDataSchema.WorkbookSchema workbookSchema : GameDataSchema.WORKBOOKS) {
            Path workbookPath = workbookDirectory.resolve(workbookSchema.fileName());
            if (!Files.isRegularFile(workbookPath)) {
                errors.add(workbookSchema.fileName() + ": required workbook is missing or is not a regular file.");
                continue;
            }

            Map<String, Set<String>> headersBySheet;
            try {
                headersBySheet = headerReader.readHeaders(workbookPath);
            } catch (IOException | InvalidFormatException | EncryptedDocumentException | POIXMLException exception) {
                String detail = exception.getMessage();
                errors.add(workbookSchema.fileName() + ": unable to read workbook"
                        + (detail == null || detail.isBlank() ? "." : ": " + detail));
                continue;
            }

            for (GameDataSchema.SheetSchema sheetSchema : workbookSchema.sheets()) {
                Set<String> headers = headersBySheet.get(sheetSchema.name());
                if (headers == null) {
                    errors.add(workbookSchema.fileName() + ": required sheet '" + sheetSchema.name() + "' is missing.");
                    continue;
                }

                for (String requiredHeader : sheetSchema.requiredHeaders()) {
                    if (!headers.contains(requiredHeader)) {
                        errors.add(workbookSchema.fileName() + " / " + sheetSchema.name()
                                + ": missing required header '" + requiredHeader + "'.");
                    }
                }
            }
        }

        return new GameDataValidationResult(errors);
    }
}
