package com.cardchess.data;

import static com.cardchess.data.GameDataTestFixtures.JSON_FILES;
import static com.cardchess.data.GameDataTestFixtures.VALID_FIXTURE_HASH;
import static com.cardchess.data.GameDataTestFixtures.writeActivePointer;
import static com.cardchess.data.GameDataTestFixtures.writeManifest;
import static com.cardchess.data.GameDataTestFixtures.writeRegistryFiles;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameDataManagementToolTest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @TempDir
    Path tempDir;

    @Test
    void rejectsInvalidStagingWithoutChangingActiveDatasetOrPointer() throws IOException {
        Path gameDataRoot = tempDir.resolve("resources").resolve("game-data");
        Path previous = seedActiveDataset(gameDataRoot, "previous", "1".repeat(64));
        Map<String, byte[]> previousBytes = snapshotDirectory(previous);
        byte[] pointerBefore = Files.readAllBytes(gameDataRoot.resolve("active-dataset.json"));
        Path staging = gameDataRoot.resolve(".staging").resolve("invalid");
        writeRegistryFiles(staging, "{");

        try {
            GameDataConversionResult result = assertDoesNotThrow(
                    () -> new GameDataManagementTool().publishStagedDataset(staging, gameDataRoot));
            assertFalse(result.isSuccessful());
        } finally {
            assertArrayEquals(pointerBefore, Files.readAllBytes(gameDataRoot.resolve("active-dataset.json")));
            assertDirectoryEquals(previousBytes, previous);
        }
    }

    @Test
    void destinationCollisionPreservesExistingActivePointerAndDataset() throws IOException {
        Path gameDataRoot = tempDir.resolve("resources").resolve("game-data");
        Path destination = seedActiveDataset(gameDataRoot, "fixture-dataset", VALID_FIXTURE_HASH);
        Map<String, byte[]> previousBytes = snapshotDirectory(destination);
        byte[] pointerBefore = Files.readAllBytes(gameDataRoot.resolve("active-dataset.json"));
        Path staging = completeStagingDataset(gameDataRoot, "fixture-dataset", VALID_FIXTURE_HASH);

        try {
            assertThrows(IOException.class, () -> new GameDataPublisher().publish(staging, gameDataRoot));
        } finally {
            assertArrayEquals(pointerBefore, Files.readAllBytes(gameDataRoot.resolve("active-dataset.json")));
            assertDirectoryEquals(previousBytes, destination);
        }
    }

    @Test
    void publishesCompleteDatasetBeforeUpdatingPointerAndKeepsPreviousDataset() throws IOException {
        Path gameDataRoot = tempDir.resolve("resources").resolve("game-data");
        Path previous = seedActiveDataset(gameDataRoot, "previous", "1".repeat(64));
        Map<String, byte[]> previousBytes = snapshotDirectory(previous);
        Path staging = completeStagingDataset(gameDataRoot, "fixture-dataset", VALID_FIXTURE_HASH);

        assertDoesNotThrow(() -> new GameDataPublisher().publish(staging, gameDataRoot));

        Path published = gameDataRoot.resolve("datasets")
                .resolve("fixture-dataset")
                .resolve(VALID_FIXTURE_HASH);
        for (String fileName : JSON_FILES) {
            assertTrue(Files.isRegularFile(published.resolve(fileName)), fileName);
        }
        assertTrue(Files.isRegularFile(published.resolve("manifest.json")));

        JsonNode pointer = OBJECT_MAPPER.readTree(gameDataRoot.resolve("active-dataset.json").toFile());
        assertEquals("fixture-dataset", pointer.get("datasetId").asText());
        assertEquals(VALID_FIXTURE_HASH, pointer.get("datasetHash").asText());
        assertDirectoryEquals(previousBytes, previous);
    }

    private Path completeStagingDataset(Path gameDataRoot, String datasetId, String datasetHash) throws IOException {
        Path staging = gameDataRoot.resolve(".staging").resolve("candidate");
        writeRegistryFiles(staging, "[]");
        writeManifest(staging, datasetId, datasetHash);
        return staging;
    }

    private static Path seedActiveDataset(Path gameDataRoot, String datasetId, String datasetHash)
            throws IOException {
        Path dataset = gameDataRoot.resolve("datasets").resolve(datasetId).resolve(datasetHash);
        Files.createDirectories(dataset);
        Files.writeString(dataset.resolve("sentinel.txt"), "previous dataset");
        writeActivePointer(gameDataRoot, datasetId, datasetHash);
        return dataset;
    }

    private static Map<String, byte[]> snapshotDirectory(Path directory) throws IOException {
        Map<String, byte[]> snapshot = new LinkedHashMap<>();
        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                snapshot.put(directory.relativize(path).toString(), Files.readAllBytes(path));
            }
        }
        return snapshot;
    }

    private static void assertDirectoryEquals(Map<String, byte[]> expected, Path directory) throws IOException {
        Map<String, byte[]> actual = snapshotDirectory(directory);
        assertEquals(expected.keySet(), actual.keySet());
        for (String fileName : expected.keySet()) {
            assertArrayEquals(expected.get(fileName), actual.get(fileName), fileName);
        }
    }
}
