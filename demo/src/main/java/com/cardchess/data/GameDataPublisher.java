package com.cardchess.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Publishes a complete validated dataset and updates the active pointer.
 */
final class GameDataPublisher {
    private static final String[] REQUIRED_FILES = {
        "cards.json", "units.json", "attacks.json", "skills.json", "abilities.json",
        "status-effects.json", "manifest.json"
    };
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    void publish(Path stagingDirectory, Path gameDataRoot) throws IOException {
        Objects.requireNonNull(stagingDirectory, "stagingDirectory");
        Objects.requireNonNull(gameDataRoot, "gameDataRoot");

        Path root = gameDataRoot.toAbsolutePath().normalize();
        Path staging = stagingDirectory.toAbsolutePath().normalize();
        if (!staging.startsWith(root) || staging.equals(root)) {
            throw new IOException("Staging directory must be beneath the game-data resource directory.");
        }
        if (!Files.isDirectory(staging)) {
            throw new IOException("Staging directory does not exist: " + stagingDirectory);
        }
        for (String fileName : REQUIRED_FILES) {
            if (!Files.isRegularFile(staging.resolve(fileName))) {
                throw new IOException("Staging directory is incomplete; missing " + fileName + ".");
            }
        }

        GameDataVersionInfo version = GameDataVersionInfo.read(staging.resolve("manifest.json"));
        validatePathComponent(version.getDatasetId(), "datasetId");
        if (!version.getDatasetHash().matches("[0-9a-f]{64}")) {
            throw new IOException("manifest.json: datasetHash must be a lowercase SHA-256 digest.");
        }

        Path destination = root.resolve("datasets")
                .resolve(version.getDatasetId())
                .resolve(version.getDatasetHash())
                .normalize();
        if (!destination.startsWith(root)) {
            throw new IOException("Manifest dataset path resolves outside the game-data resource directory.");
        }
        if (Files.exists(destination)) {
            throw new FileAlreadyExistsException(destination.toString());
        }

        Files.createDirectories(destination.getParent());
        try {
            Files.move(staging, destination, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            throw new IOException("The complete dataset cannot be atomically published on this filesystem.", exception);
        }

        Path pointerTemporaryFile = Files.createTempFile(root, "active-dataset-", ".json");
        try {
            Map<String, String> pointer = new LinkedHashMap<>();
            pointer.put("datasetId", version.getDatasetId());
            pointer.put("datasetHash", version.getDatasetHash());
            OBJECT_MAPPER.writeValue(pointerTemporaryFile.toFile(), pointer);
            try {
                Files.move(
                        pointerTemporaryFile,
                        root.resolve("active-dataset.json"),
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                throw new IOException("The active dataset pointer cannot be atomically replaced.", exception);
            }
        } finally {
            Files.deleteIfExists(pointerTemporaryFile);
        }
    }

    private static void validatePathComponent(String value, String field) throws IOException {
        Path component = Path.of(value);
        if (value.isBlank() || component.isAbsolute() || component.getNameCount() != 1
                || value.equals(".") || value.equals("..") || value.contains("/") || value.contains("\\")) {
            throw new IOException("manifest.json: '" + field + "' is not a valid dataset path component.");
        }
    }
}
