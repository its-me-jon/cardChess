package com.cardchess.data;

import static com.cardchess.data.GameDataTestFixtures.PROJECT_WORKBOOKS;
import static com.cardchess.data.GameDataTestFixtures.WORKBOOK_FILES;
import static com.cardchess.data.GameDataTestFixtures.appendAttackEffect;
import static com.cardchess.data.GameDataTestFixtures.copyWorkbooks;
import static com.cardchess.data.GameDataTestFixtures.seedActiveDataset;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExcelGameDataConverterTest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String DATASET_ID = "card-chess-presentation-v1";

    @TempDir
    Path tempDir;

    @Test
    void convertsPresentationRowsAndNestedEffectsInOrder() throws IOException {
        Path workbooks = copyWorkbooks(tempDir);
        appendAttackEffect(workbooks.resolve("Effects.xlsx"), 7);
        Path output = tempDir.resolve("converted");

        GameDataConversionResult result = assertDoesNotThrow(
                () -> new ExcelGameDataConverter().convert(workbooks, output));

        assertTrue(result.isSuccessful(), () -> String.join(System.lineSeparator(), result.getErrors()));
        for (String fileName : GameDataTestFixtures.JSON_FILES) {
            assertTrue(Files.isRegularFile(output.resolve(fileName)), fileName);
        }

        JsonNode cards = OBJECT_MAPPER.readTree(output.resolve("cards.json").toFile());
        assertEquals(7, cards.size());
        assertEquals("C101", cards.get(0).get("id").asText());
        assertEquals("PRES_BULWARK_CARD", cards.get(0).get("identifier").asText());
        assertEquals("UNIT", cards.get(0).get("cardType").asText());
        assertEquals("PRES_BULWARK", cards.get(0).get("definitionIdentifier").asText());
        assertEquals("ATTACK", cards.get(4).get("cardType").asText());
        assertEquals("SKILL", cards.get(6).get("cardType").asText());
        assertEquals("PRES_INSIGHT", cards.get(6).get("definitionIdentifier").asText());

        JsonNode units = OBJECT_MAPPER.readTree(output.resolve("units.json").toFile());
        assertEquals(5, units.size());
        assertEquals("PRES_PLAYER_UNIT", units.get(0).get("identifier").asText());
        assertEquals("PRES_STRIKE", units.get(4).get("attacks").get(0).asText());
        assertEquals("PRES_SWEEP", units.get(4).get("attacks").get(1).asText());

        JsonNode attacks = OBJECT_MAPPER.readTree(output.resolve("attacks.json").toFile());
        assertEquals("PRES_STRIKE", attacks.get(0).get("identifier").asText());
        assertEquals("PRES_SWEEP", attacks.get(1).get("identifier").asText());
        JsonNode strikeEffects = attacks.get(0).get("effects");
        assertEquals(2, strikeEffects.size());
        assertEquals(4, strikeEffects.get(0).get("amount").asInt());
        assertEquals(7, strikeEffects.get(1).get("amount").asInt());
        assertEquals(2, attacks.get(1).get("effects").get(0).get("amount").asInt());

        JsonNode skills = OBJECT_MAPPER.readTree(output.resolve("skills.json").toFile());
        assertEquals("PRES_INSIGHT", skills.get(0).get("identifier").asText());
        assertEquals(2, skills.get(0).get("effects").get(0).get("amount").asInt());
    }

    @Test
    void orchestratesConversionAndPublishesManifestForPresentationDataset() throws IOException {
        Path gameDataRoot = tempDir.resolve("resources").resolve("game-data");

        GameDataConversionResult result = assertDoesNotThrow(
                () -> new GameDataManagementTool().convertAndPublish(PROJECT_WORKBOOKS, gameDataRoot, DATASET_ID));

        assertTrue(result.isSuccessful(), () -> String.join(System.lineSeparator(), result.getErrors()));
        JsonNode pointer = OBJECT_MAPPER.readTree(gameDataRoot.resolve("active-dataset.json").toFile());
        Path published = gameDataRoot.resolve("datasets")
                .resolve(pointer.get("datasetId").asText())
                .resolve(pointer.get("datasetHash").asText());
        for (String fileName : GameDataTestFixtures.JSON_FILES) {
            assertTrue(Files.isRegularFile(published.resolve(fileName)), fileName);
        }
        assertTrue(Files.isRegularFile(published.resolve("manifest.json")));

        JsonNode manifest = OBJECT_MAPPER.readTree(published.resolve("manifest.json").toFile());
        assertEquals(DATASET_ID, manifest.get("datasetId").asText());
        assertEquals("1", manifest.get("schemaVersion").asText());
        assertEquals("1.0.0", manifest.get("converterVersion").asText());
        assertEquals(WORKBOOK_FILES.size(), manifest.get("workbooks").size());
        assertTrue(manifest.get("datasetHash").asText().matches("[0-9a-f]{64}"));
    }

    @Test
    void representsEmptyOptionalDefinitionCollectionsAsArrays() throws IOException {
        Path output = tempDir.resolve("converted");

        GameDataConversionResult result = assertDoesNotThrow(
                () -> new ExcelGameDataConverter().convert(PROJECT_WORKBOOKS, output));

        assertTrue(result.isSuccessful(), () -> String.join(System.lineSeparator(), result.getErrors()));
        assertTrue(OBJECT_MAPPER.readTree(output.resolve("abilities.json").toFile()).isArray());
        assertEquals(0, OBJECT_MAPPER.readTree(output.resolve("abilities.json").toFile()).size());
        assertTrue(OBJECT_MAPPER.readTree(output.resolve("status-effects.json").toFile()).isArray());
        assertEquals(0, OBJECT_MAPPER.readTree(output.resolve("status-effects.json").toFile()).size());
    }

    @Test
    void recordsRawByteHashesForAllSourceWorkbooks() throws Exception {
        Path workbooks = copyWorkbooks(tempDir);

        GameDataVersionInfo version = assertDoesNotThrow(
                () -> GameDataVersionInfo.fromWorkbooks(DATASET_ID, workbooks));

        assertEquals(WORKBOOK_FILES.size(), version.getWorkbooks().size());
        for (String fileName : WORKBOOK_FILES) {
            assertEquals(sha256(Files.readAllBytes(workbooks.resolve(fileName))), version.getWorkbooks().get(fileName));
        }
    }

    @Test
    void calculatesCanonicalKnownHashIndependentOfMapInsertionOrder() {
        List<String> names = List.of(
                "AbilityTriggers.xlsx",
                "Definitions.xlsx",
                "Effects.xlsx",
                "References.xlsx",
                "Relationships.xlsx",
                "StatusEffects.xlsx");
        List<String> digests = List.of(
                "a".repeat(64), "b".repeat(64), "c".repeat(64),
                "d".repeat(64), "e".repeat(64), "f".repeat(64));
        Map<String, String> forward = new LinkedHashMap<>();
        Map<String, String> reverse = new LinkedHashMap<>();
        for (int index = 0; index < names.size(); index++) {
            forward.put(names.get(index), digests.get(index));
            reverse.put(names.get(names.size() - index - 1), digests.get(digests.size() - index - 1));
        }

        String forwardHash = assertDoesNotThrow(
                () -> GameDataVersionInfo.calculateDatasetHash("1", "1.0.0", forward));
        String reverseHash = assertDoesNotThrow(
                () -> GameDataVersionInfo.calculateDatasetHash("1", "1.0.0", reverse));

        assertEquals("8ccc4c8237157e9d50d5af15ef27b2b2f6f4a2cc3f9d819c67daf9585fd97fc1", forwardHash);
        assertEquals(forwardHash, reverseHash);
    }

    @Test
    void reportsMissingWorkbookAndPreservesActiveDataset() throws IOException {
        Path workbooks = copyWorkbooks(tempDir);
        Files.delete(workbooks.resolve("StatusEffects.xlsx"));
        Path gameDataRoot = tempDir.resolve("resources").resolve("game-data");
        Path previous = seedActiveDataset(gameDataRoot, "previous", "1".repeat(64));
        byte[] pointerBefore = Files.readAllBytes(gameDataRoot.resolve("active-dataset.json"));
        byte[] datasetBefore = Files.readAllBytes(previous.resolve("sentinel.txt"));

        try {
            GameDataConversionResult result = assertDoesNotThrow(
                    () -> new GameDataManagementTool().convertAndPublish(workbooks, gameDataRoot, DATASET_ID));
            assertFalse(result.isSuccessful());
            assertContains(result.getErrors(), "StatusEffects.xlsx");
        } finally {
            assertArrayEquals(pointerBefore, Files.readAllBytes(gameDataRoot.resolve("active-dataset.json")));
            assertArrayEquals(datasetBefore, Files.readAllBytes(previous.resolve("sentinel.txt")));
        }
    }

    @Test
    void reportsMalformedWorkbookAndPreservesActiveDataset() throws IOException {
        Path workbooks = copyWorkbooks(tempDir);
        Files.writeString(workbooks.resolve("Definitions.xlsx"), "not an xlsx workbook");
        Path gameDataRoot = tempDir.resolve("resources").resolve("game-data");
        Path previous = seedActiveDataset(gameDataRoot, "previous", "1".repeat(64));
        byte[] pointerBefore = Files.readAllBytes(gameDataRoot.resolve("active-dataset.json"));
        byte[] datasetBefore = Files.readAllBytes(previous.resolve("sentinel.txt"));

        try {
            GameDataConversionResult result = assertDoesNotThrow(
                    () -> new GameDataManagementTool().convertAndPublish(workbooks, gameDataRoot, DATASET_ID));
            assertFalse(result.isSuccessful());
            assertContains(result.getErrors(), "Definitions.xlsx");
        } finally {
            assertArrayEquals(pointerBefore, Files.readAllBytes(gameDataRoot.resolve("active-dataset.json")));
            assertArrayEquals(datasetBefore, Files.readAllBytes(previous.resolve("sentinel.txt")));
        }
    }

    @Test
    void leavesCommittedSourceWorkbooksByteForByteUnchanged() throws IOException {
        Map<String, byte[]> sourceBytes = snapshotWorkbooks(PROJECT_WORKBOOKS);
        Path output = tempDir.resolve("converted");

        try {
            GameDataConversionResult result = assertDoesNotThrow(
                    () -> new ExcelGameDataConverter().convert(PROJECT_WORKBOOKS, output));
            assertTrue(result.isSuccessful(), () -> String.join(System.lineSeparator(), result.getErrors()));
        } finally {
            for (String fileName : WORKBOOK_FILES) {
                assertArrayEquals(sourceBytes.get(fileName), Files.readAllBytes(PROJECT_WORKBOOKS.resolve(fileName)));
            }
        }
    }

    private static Map<String, byte[]> snapshotWorkbooks(Path directory) throws IOException {
        Map<String, byte[]> snapshot = new LinkedHashMap<>();
        for (String fileName : WORKBOOK_FILES) {
            snapshot.put(fileName, Files.readAllBytes(directory.resolve(fileName)));
        }
        return snapshot;
    }

    private static String sha256(byte[] input) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(input);
        StringBuilder hexadecimal = new StringBuilder(digest.length * 2);
        for (byte value : digest) {
            hexadecimal.append(String.format("%02x", value & 0xff));
        }
        return hexadecimal.toString();
    }

    private static void assertContains(List<String> errors, String expected) {
        assertTrue(errors.stream().anyMatch(error -> error.contains(expected)),
                () -> "Expected an error containing '" + expected + "', got: " + errors);
    }
}
