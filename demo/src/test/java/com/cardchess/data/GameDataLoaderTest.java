package com.cardchess.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.abilities.AbilityDefinition;
import com.cardchess.model.cards.AttackCardDefinition;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.cards.SkillCardDefinition;
import com.cardchess.model.cards.UnitCardDefinition;
import com.cardchess.model.effects.AttackDefinition;
import com.cardchess.model.effects.EffectType;
import com.cardchess.model.effects.SkillDefinition;
import com.cardchess.model.status.StatusEffectDefinition;
import com.cardchess.model.targeting.TargetSelectionMethod;
import com.cardchess.model.targeting.TargetSelectionPattern;
import com.cardchess.model.targeting.TargetSpecification;
import com.cardchess.model.units.UnitDefinition;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameDataLoaderTest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Path PACKAGED_GAME_DATA = Path.of("src/main/resources/game-data");

    @TempDir
    Path tempDir;

    @Test
    void loadsPublishedPresentationDatasetAndAllCardDefinitionTypes() throws IOException {
        GameData gameData = new GameDataLoader().load();

        UnitCardDefinition unitCard = assertInstanceOf(
                UnitCardDefinition.class, gameData.getDefinitionById(CardDefinition.class, "C101"));
        AttackCardDefinition attackCard = assertInstanceOf(
                AttackCardDefinition.class, gameData.getDefinitionById(CardDefinition.class, "C105"));
        SkillCardDefinition skillCard = assertInstanceOf(
                SkillCardDefinition.class, gameData.getDefinitionById(CardDefinition.class, "C107"));
        assertEquals("PRES_BULWARK", unitCard.getUnitDefinition().getIdentifier());
        assertSame(
                gameData.getDefinitionByIdentifier(AttackDefinition.class, "PRES_STRIKE"),
                attackCard.getAttackDefinition());
        assertSame(
                gameData.getDefinitionByIdentifier(SkillDefinition.class, "PRES_INSIGHT"),
                skillCard.getSkillDefinition());
    }

    @Test
    void resolvesUnitAttackAndSkillReferencesInJsonArrayOrder() throws IOException {
        Path resourceRoot = copyPackagedGameData();
        Path unitsFile = selectedDatasetDirectory(resourceRoot).resolve("units.json");
        ArrayNode units = (ArrayNode) OBJECT_MAPPER.readTree(unitsFile.toFile());
        Path skillsFile = selectedDatasetDirectory(resourceRoot).resolve("skills.json");
        ArrayNode skills = (ArrayNode) OBJECT_MAPPER.readTree(skillsFile.toFile());
        ObjectNode additionalSkill = ((ObjectNode) skills.get(0)).deepCopy();
        additionalSkill.put("id", "S102");
        additionalSkill.put("identifier", "PRES_INSIGHT_ALT");
        additionalSkill.put("displayName", "Insight Alternate");
        skills.add(additionalSkill);
        OBJECT_MAPPER.writeValue(skillsFile.toFile(), skills);
        for (JsonNode node : units) {
            if (node.get("identifier").asText().equals("PRES_WARDEN")) {
                ((ObjectNode) node).set(
                        "skills",
                        OBJECT_MAPPER.createArrayNode()
                                .add("PRES_INSIGHT_ALT")
                                .add("PRES_INSIGHT"));
            }
        }
        OBJECT_MAPPER.writeValue(unitsFile.toFile(), units);

        GameData gameData = loadFrom(resourceRoot);
        UnitDefinition warden = gameData.getDefinitionByIdentifier(UnitDefinition.class, "PRES_WARDEN");

        assertEquals(
                java.util.List.of("PRES_STRIKE", "PRES_SWEEP"),
                warden.getAttacks().stream().map(AttackDefinition::getIdentifier).toList());
        assertEquals(
                java.util.List.of("PRES_INSIGHT_ALT", "PRES_INSIGHT"),
                warden.getSkills().stream().map(SkillDefinition::getIdentifier).toList());
    }

    @Test
    void constructsEffectsAndConfiguredTargetSelectionRules() throws IOException {
        GameData gameData = new GameDataLoader().load();
        AttackDefinition strike = gameData.getDefinitionByIdentifier(AttackDefinition.class, "PRES_STRIKE");
        var effect = strike.getEffects().get(0);
        var rule = effect.getTargetSelectionRule();

        assertEquals(EffectType.DAMAGE, effect.getType());
        assertEquals(4, effect.getAmount());
        assertEquals("Strike", strike.generateDescription());
        assertEquals(3, strike.getMaxRange());
        assertFalse(strike.requiresLineOfSight());
        assertEquals(TargetSpecification.ENEMY_UNIT, rule.getTargetSpecification());
        assertEquals(TargetSelectionMethod.PLAYER_SELECTED, rule.getSelectionMethod());
        assertEquals(TargetSelectionPattern.SINGLE_TARGET, rule.getSelectionPattern());
        assertTrue(rule.getUnitTypeIdentifiers().isEmpty());
        assertEquals(
                "Insight",
                gameData.getDefinitionByIdentifier(SkillDefinition.class, "PRES_INSIGHT").generateDescription());

        assertThrows(IllegalArgumentException.class,
                () -> gameData.getDefinitionByIdentifier(AbilityDefinition.class, "UNSUPPORTED"));
        assertThrows(IllegalArgumentException.class,
                () -> gameData.getDefinitionByIdentifier(StatusEffectDefinition.class, "UNSUPPORTED"));
    }

    @Test
    void rejectsMissingOrMalformedActivePointer() throws IOException {
        Path emptyRoot = Files.createDirectory(tempDir.resolve("empty-classpath"));
        IOException missing = assertThrows(IOException.class, () -> loadFrom(emptyRoot));
        assertTrue(missing.getMessage().contains("active-dataset.json"));

        Path malformedRoot = copyPackagedGameData();
        Files.writeString(malformedRoot.resolve("game-data").resolve("active-dataset.json"), "{");
        IOException malformed = assertThrows(IOException.class, () -> loadFrom(malformedRoot));
        assertTrue(malformed.getMessage().contains("active-dataset.json"));
    }

    @Test
    void rejectsInvalidPointerHashAndManifestSelectionMismatch() throws IOException {
        Path invalidHashRoot = copyPackagedGameData();
        Path pointerFile = invalidHashRoot.resolve("game-data").resolve("active-dataset.json");
        ObjectNode invalidPointer = (ObjectNode) OBJECT_MAPPER.readTree(pointerFile.toFile());
        invalidPointer.put("datasetHash", "not-a-hash");
        OBJECT_MAPPER.writeValue(pointerFile.toFile(), invalidPointer);
        IOException invalidHash = assertThrows(IOException.class, () -> loadFrom(invalidHashRoot));
        assertTrue(invalidHash.getMessage().contains("datasetHash"));

        Path mismatchRoot = copyPackagedGameData();
        Path manifestFile = selectedDatasetDirectory(mismatchRoot).resolve("manifest.json");
        ObjectNode manifest = (ObjectNode) OBJECT_MAPPER.readTree(manifestFile.toFile());
        manifest.put("datasetId", "different-dataset");
        OBJECT_MAPPER.writeValue(manifestFile.toFile(), manifest);
        IOException mismatch = assertThrows(IOException.class, () -> loadFrom(mismatchRoot));
        assertTrue(mismatch.getMessage().contains("do not match active-dataset.json"));
    }

    @Test
    void rejectsMissingManifestOrRegistryFile() throws IOException {
        Path missingManifestRoot = copyPackagedGameData();
        Files.delete(selectedDatasetDirectory(missingManifestRoot).resolve("manifest.json"));
        IOException missingManifest = assertThrows(IOException.class, () -> loadFrom(missingManifestRoot));
        assertTrue(missingManifest.getMessage().contains("manifest.json"));

        Path missingRegistryRoot = copyPackagedGameData();
        Files.delete(selectedDatasetDirectory(missingRegistryRoot).resolve("cards.json"));
        IOException missingRegistry = assertThrows(IOException.class, () -> loadFrom(missingRegistryRoot));
        assertTrue(missingRegistry.getMessage().contains("cards.json"));
    }

    @Test
    void rejectsMalformedManifest() throws IOException {
        Path resourceRoot = copyPackagedGameData();
        Files.writeString(selectedDatasetDirectory(resourceRoot).resolve("manifest.json"), "{");

        IOException malformed = assertThrows(IOException.class, () -> loadFrom(resourceRoot));

        assertTrue(malformed.getMessage().contains("manifest.json"));
    }

    @Test
    void rejectsMalformedJsonAndUnresolvedReferences() throws IOException {
        Path malformedRoot = copyPackagedGameData();
        Files.writeString(selectedDatasetDirectory(malformedRoot).resolve("cards.json"), "{");
        IOException malformed = assertThrows(IOException.class, () -> loadFrom(malformedRoot));
        assertTrue(malformed.getMessage().contains("cards.json"));

        Path unresolvedRoot = copyPackagedGameData();
        Path cardsFile = selectedDatasetDirectory(unresolvedRoot).resolve("cards.json");
        ArrayNode cards = (ArrayNode) OBJECT_MAPPER.readTree(cardsFile.toFile());
        ((ObjectNode) cards.get(0)).put("definitionIdentifier", "MISSING_UNIT");
        OBJECT_MAPPER.writeValue(cardsFile.toFile(), cards);
        IOException unresolved = assertThrows(IOException.class, () -> loadFrom(unresolvedRoot));
        assertTrue(unresolved.getMessage().contains("MISSING_UNIT"));
    }

    @Test
    void rejectsNullEffectAmountAndDoesNotCachePartialGameData() throws IOException {
        Path resourceRoot = copyPackagedGameData();
        Path attacksFile = selectedDatasetDirectory(resourceRoot).resolve("attacks.json");
        ArrayNode attacks = (ArrayNode) OBJECT_MAPPER.readTree(attacksFile.toFile());
        ((ObjectNode) attacks.get(0).get("effects").get(0)).putNull("amount");
        OBJECT_MAPPER.writeValue(attacksFile.toFile(), attacks);

        try (URLClassLoader classLoader = classLoader(resourceRoot)) {
            GameDataLoader loader = new GameDataLoader(classLoader);
            IOException invalid = assertThrows(IOException.class, loader::load);
            assertTrue(invalid.getMessage().contains("amount"));

            Files.copy(
                    datasetDirectory(PACKAGED_GAME_DATA).resolve("attacks.json"),
                    attacksFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            assertNotNull(loader.load());
        }
    }

    private Path copyPackagedGameData() throws IOException {
        Path copyRoot = Files.createTempDirectory(tempDir, "classpath-");
        Path gameDataRoot = copyRoot.resolve("game-data");
        try (Stream<Path> paths = Files.walk(PACKAGED_GAME_DATA)) {
            for (Path source : paths.toList()) {
                Path destination = gameDataRoot.resolve(PACKAGED_GAME_DATA.relativize(source).toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(source, destination);
                }
            }
        }
        return copyRoot;
    }

    private static Path selectedDatasetDirectory(Path resourceRoot) throws IOException {
        return datasetDirectory(resourceRoot.resolve("game-data"));
    }

    private static Path datasetDirectory(Path gameDataRoot) throws IOException {
        JsonNode pointer = OBJECT_MAPPER.readTree(gameDataRoot.resolve("active-dataset.json").toFile());
        return gameDataRoot.resolve("datasets")
                .resolve(pointer.get("datasetId").asText())
                .resolve(pointer.get("datasetHash").asText());
    }

    private static GameData loadFrom(Path resourceRoot) throws IOException {
        try (URLClassLoader classLoader = classLoader(resourceRoot)) {
            return new GameDataLoader(classLoader).load();
        }
    }

    private static URLClassLoader classLoader(Path resourceRoot) throws IOException {
        URL root = resourceRoot.toUri().toURL();
        return new URLClassLoader(new URL[] {root}, null);
    }
}
