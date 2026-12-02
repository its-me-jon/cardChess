package com.cardchess.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Orchestrates workbook validation, conversion, JSON validation, and publication.
 */
public final class GameDataManagementTool {
    private final GameDataValidator validator = new GameDataValidator();
    private final ExcelGameDataConverter converter = new ExcelGameDataConverter();
    private final GameDataPublisher publisher = new GameDataPublisher();

    /**
     * Creates the dataset management orchestrator.
     */
    public GameDataManagementTool() {
    }

    GameDataConversionResult convertAndPublish(
            Path workbookDirectory, Path gameDataRoot, String datasetId) {
        Objects.requireNonNull(workbookDirectory, "workbookDirectory");
        Objects.requireNonNull(gameDataRoot, "gameDataRoot");
        Objects.requireNonNull(datasetId, "datasetId");

        GameDataValidationResult workbookValidation = validator.validateWorkbooks(workbookDirectory);
        if (!workbookValidation.isValid()) {
            return new GameDataConversionResult(false, workbookValidation.getErrors());
        }

        List<String> errors = new ArrayList<>();
        Path stagingDirectory = null;
        boolean successful = false;
        try {
            GameDataVersionInfo initialVersion = GameDataVersionInfo.fromWorkbooks(datasetId, workbookDirectory);
            Files.createDirectories(gameDataRoot);
            Path stagingParent = gameDataRoot.resolve(".staging");
            Files.createDirectories(stagingParent);
            stagingDirectory = Files.createTempDirectory(stagingParent, "dataset-");

            GameDataConversionResult conversion = converter.convert(workbookDirectory, stagingDirectory);
            if (!conversion.isSuccessful()) {
                errors.addAll(conversion.getErrors());
            } else {
                initialVersion.write(stagingDirectory.resolve("manifest.json"));
                GameDataValidationResult jsonValidation = validator.validateJson(stagingDirectory);
                if (!jsonValidation.isValid()) {
                    errors.addAll(jsonValidation.getErrors());
                } else {
                    GameDataVersionInfo finalVersion = GameDataVersionInfo.fromWorkbooks(datasetId, workbookDirectory);
                    if (!initialVersion.getWorkbooks().equals(finalVersion.getWorkbooks())) {
                        errors.add("Source workbook bytes changed during conversion; dataset was not published.");
                    } else {
                        publisher.publish(stagingDirectory, gameDataRoot);
                        successful = true;
                    }
                }
            }
        } catch (IOException | IllegalArgumentException exception) {
            errors.add("Dataset conversion or publication failed: " + exception.getMessage());
        } finally {
            if (stagingDirectory != null && Files.exists(stagingDirectory)) {
                try {
                    deleteTree(stagingDirectory);
                } catch (IOException exception) {
                    errors.add("Unable to remove conversion staging directory: " + exception.getMessage());
                }
            }
        }
        return new GameDataConversionResult(successful && errors.isEmpty(), errors);
    }

    GameDataConversionResult publishStagedDataset(Path stagingDirectory, Path gameDataRoot) {
        Objects.requireNonNull(stagingDirectory, "stagingDirectory");
        Objects.requireNonNull(gameDataRoot, "gameDataRoot");
        GameDataValidationResult validation = validator.validateJson(stagingDirectory);
        if (!validation.isValid()) {
            return new GameDataConversionResult(false, validation.getErrors());
        }
        try {
            publisher.publish(stagingDirectory, gameDataRoot);
            return new GameDataConversionResult(true, List.of());
        } catch (IOException exception) {
            return new GameDataConversionResult(
                    false, List.of("Dataset publication failed: " + exception.getMessage()));
        }
    }

    private static void deleteTree(Path directory) throws IOException {
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(directory)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }
}
