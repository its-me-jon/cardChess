package com.cardchess.data;

import static com.cardchess.data.GameDataTestFixtures.VALID_FIXTURE_HASH;
import static com.cardchess.data.GameDataTestFixtures.writeManifest;
import static com.cardchess.data.GameDataTestFixtures.writeRegistryFiles;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameDataValidatorJsonTest {
    @TempDir
    Path tempDir;

    @Test
    void rejectsMissingJsonRegistryFiles() {
        Path jsonDirectory = tempDir.resolve("json");

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertContains(result.getErrors(), "cards.json");
    }

    @Test
    void rejectsMalformedRegistryJson() throws IOException {
        Path jsonDirectory = validFixture("[]");
        Files.writeString(jsonDirectory.resolve("cards.json"), "{");

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertContains(result.getErrors(), "cards.json");
    }

    @Test
    void rejectsEmptyRegistryJson() throws IOException {
        Path jsonDirectory = validFixture("[]");
        Files.writeString(jsonDirectory.resolve("cards.json"), "");

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertContains(result.getErrors(), "JSON document is empty");
    }

    @Test
    void rejectsAbilityDefinitionsWithoutAnEffectsArray() throws IOException {
        Path jsonDirectory = validFixture("[]");
        Files.writeString(
                jsonDirectory.resolve("abilities.json"),
                """
                [{
                  "id": "A1",
                  "identifier": "ABILITY",
                  "displayName": "Ability",
                  "activationType": "PASSIVE",
                  "triggers": []
                }]
                """);

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertContains(result.getErrors(), "abilities.json / row 1 / effects");
    }

    @Test
    void rejectsManifestWithMissingRequiredFields() throws IOException {
        Path jsonDirectory = validFixture("[]");
        Files.writeString(jsonDirectory.resolve("manifest.json"), "{}");

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertContains(result.getErrors(), "manifest.json");
    }

    @Test
    void rejectsIncorrectCanonicalDatasetHash() throws IOException {
        Path jsonDirectory = validFixture("[]");
        writeManifest(jsonDirectory, "fixture-dataset", "0".repeat(64));

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error ->
                error.toLowerCase().contains("hash") || error.contains("datasetHash")),
                () -> "Expected a hash error, got: " + result.getErrors());
    }

    @Test
    void rejectsUnresolvedCardDefinitionReference() throws IOException {
        String orphanCard = """
                [{
                  "id": "C999",
                  "identifier": "ORPHAN_CARD",
                  "displayName": "Orphan",
                  "cardType": "UNIT",
                  "definitionIdentifier": "MISSING_UNIT"
                }]
                """;
        Path jsonDirectory = validFixture(orphanCard);

        GameDataValidationResult result = assertDoesNotThrow(
                () -> new GameDataValidator().validateJson(jsonDirectory));

        assertFalse(result.isValid());
        assertContains(result.getErrors(), "MISSING_UNIT");
    }

    private Path validFixture(String cardsJson) throws IOException {
        Path directory = tempDir.resolve("json");
        writeRegistryFiles(directory, cardsJson);
        writeManifest(directory, "fixture-dataset", VALID_FIXTURE_HASH);
        return directory;
    }

    private static void assertContains(List<String> errors, String expected) {
        assertTrue(errors.stream().anyMatch(error -> error.contains(expected)),
                () -> "Expected an error containing '" + expected + "', got: " + errors);
    }
}
