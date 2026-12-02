package com.cardchess.data;

import com.cardchess.model.GameDefinition;
import com.cardchess.model.abilities.AbilityDefinition;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.effects.AttackDefinition;
import com.cardchess.model.effects.SkillDefinition;
import com.cardchess.model.status.StatusEffectDefinition;
import com.cardchess.model.units.UnitDefinition;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Loads and validates the selected packaged JSON dataset.
 *
 * <p>Loading is transactional: no {@link GameData} is returned until all files validate
 * and every supported reference has been resolved.</p>
 */
public final class GameDataLoader {
    private static final String RESOURCE_ROOT = "game-data/";
    private static final String POINTER_FILE = "active-dataset.json";
    private static final List<String> REGISTRY_FILES = List.of(
            "cards.json",
            "units.json",
            "attacks.json",
            "skills.json",
            "abilities.json",
            "status-effects.json");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final ClassLoader classLoader;
    private final GameDataValidator validator = new GameDataValidator();
    private final GameDataFactory factory = new GameDataFactory();

    /**
     * Creates a loader for packaged game-data resources.
     */
    public GameDataLoader() {
        this(GameDataLoader.class.getClassLoader());
    }

    GameDataLoader(ClassLoader classLoader) {
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader");
    }

    /**
     * Loads the dataset selected by the packaged active pointer.
     *
     * @return complete game data
     * @throws IOException if a selected resource is missing, invalid, or unsupported
     */
    public GameData load() throws IOException {
        JsonNode pointer = readPointer();
        String datasetId = requiredPointerText(pointer, "datasetId");
        String datasetHash = requiredPointerText(pointer, "datasetHash");
        validateDatasetPathPart(datasetId, "datasetId");
        if (!datasetHash.matches("[0-9a-f]{64}")) {
            throw new IOException("game-data/" + POINTER_FILE
                    + ": 'datasetHash' must be a lowercase SHA-256 digest.");
        }

        String datasetResourceRoot = RESOURCE_ROOT
                + "datasets/" + datasetId + "/" + datasetHash + "/";
        Path validationDirectory = Files.createTempDirectory("cardchess-game-data-");
        try {
            copyRequiredResource(datasetResourceRoot + "manifest.json", validationDirectory.resolve("manifest.json"));
            for (String fileName : REGISTRY_FILES) {
                copyRequiredResource(datasetResourceRoot + fileName, validationDirectory.resolve(fileName));
            }

            GameDataValidationResult validation = validator.validateJson(validationDirectory);
            if (!validation.isValid()) {
                throw new IOException("Selected dataset '" + datasetId + "' is invalid: "
                        + String.join(" ", validation.getErrors()));
            }
            validateManifestSelection(validationDirectory.resolve("manifest.json"), datasetId, datasetHash);

            JsonNode abilitiesJson = readJson(validationDirectory.resolve("abilities.json"));
            JsonNode statusEffectsJson = readJson(validationDirectory.resolve("status-effects.json"));
            GameDefinitionRegistry<StatusEffectDefinition> statusEffects =
                    createDefinitionRegistry(loadStatusEffects(statusEffectsJson));
            GameDefinitionRegistry<AttackDefinition> attacks =
                    createDefinitionRegistry(loadAttacks(readJson(validationDirectory.resolve("attacks.json")),
                            statusEffects));
            GameDefinitionRegistry<SkillDefinition> skills =
                    createDefinitionRegistry(loadSkills(readJson(validationDirectory.resolve("skills.json")),
                            statusEffects));
            GameDefinitionRegistry<AbilityDefinition> abilities = createDefinitionRegistry(loadAbilities(abilitiesJson));
            GameDefinitionRegistry<UnitDefinition> units =
                    createDefinitionRegistry(loadUnits(readJson(validationDirectory.resolve("units.json")),
                            attacks, skills, abilities));
            GameDefinitionRegistry<CardDefinition> cards =
                    createDefinitionRegistry(loadCards(readJson(validationDirectory.resolve("cards.json")),
                            units, attacks, skills));

            return new GameData(cards, units, abilities, attacks, skills, statusEffects);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Unable to construct selected game-data dataset '" + datasetId
                    + "': " + exception.getMessage(), exception);
        } finally {
            deleteTree(validationDirectory);
        }
    }

    private JsonNode readPointer() throws IOException {
        String resource = RESOURCE_ROOT + POINTER_FILE;
        try (InputStream input = classLoader.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Missing packaged active dataset pointer '" + resource + "'.");
            }
            JsonNode pointer = OBJECT_MAPPER.readTree(input);
            if (pointer == null || !pointer.isObject()) {
                throw new IOException(resource + ": expected a JSON object.");
            }
            return pointer;
        } catch (JsonProcessingException exception) {
            throw new IOException(resource + ": invalid JSON: " + exception.getOriginalMessage(), exception);
        }
    }

    private String requiredPointerText(JsonNode pointer, String field) throws IOException {
        JsonNode value = pointer.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank()) {
            throw new IOException("game-data/" + POINTER_FILE + ": '" + field + "' must be a nonblank string.");
        }
        return value.textValue();
    }

    private void copyRequiredResource(String resource, Path destination) throws IOException {
        try (InputStream input = classLoader.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Missing packaged game-data resource '" + resource + "'.");
            }
            Files.copy(input, destination);
        }
    }

    private static void validateDatasetPathPart(String value, String field) throws IOException {
        try {
            Path component = Path.of(value);
            if (value.equals(".") || value.equals("..") || value.contains("/") || value.contains("\\")
                    || component.isAbsolute() || component.getNameCount() != 1) {
                throw new IOException(
                        "game-data/" + POINTER_FILE + ": '" + field + "' is not a valid path component.");
            }
        } catch (InvalidPathException exception) {
            throw new IOException("game-data/" + POINTER_FILE + ": '" + field + "' is not a valid path component.");
        }
    }

    private static void validateManifestSelection(Path manifestPath, String datasetId, String datasetHash)
            throws IOException {
        JsonNode manifest = readJson(manifestPath);
        if (!datasetId.equals(requiredManifestText(manifest, "datasetId"))
                || !datasetHash.equals(requiredManifestText(manifest, "datasetHash"))) {
            throw new IOException("manifest.json datasetId/datasetHash do not match active-dataset.json.");
        }
    }

    private static String requiredManifestText(JsonNode manifest, String field) throws IOException {
        JsonNode value = manifest.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank()) {
            throw new IOException("manifest.json: '" + field + "' must be a nonblank string.");
        }
        return value.textValue();
    }

    private List<StatusEffectDefinition> loadStatusEffects(JsonNode registry) throws IOException {
        requireEmptyUnsupportedRegistry(registry, "status-effects.json", "status effect");
        return List.of();
    }

    private List<AbilityDefinition> loadAbilities(JsonNode registry) throws IOException {
        requireEmptyUnsupportedRegistry(registry, "abilities.json", "ability");
        return List.of();
    }

    private List<AttackDefinition> loadAttacks(
            JsonNode registry, GameDefinitionRegistry<StatusEffectDefinition> statusEffects) {
        return createDefinitions(registry, node -> factory.createAttack(node, statusEffects));
    }

    private List<SkillDefinition> loadSkills(
            JsonNode registry, GameDefinitionRegistry<StatusEffectDefinition> statusEffects) {
        return createDefinitions(registry, node -> factory.createSkill(node, statusEffects));
    }

    private List<UnitDefinition> loadUnits(
            JsonNode registry,
            GameDefinitionRegistry<AttackDefinition> attacks,
            GameDefinitionRegistry<SkillDefinition> skills,
            GameDefinitionRegistry<AbilityDefinition> abilities) {
        return createDefinitions(registry, node -> factory.createUnit(node, attacks, skills, abilities));
    }

    private List<CardDefinition> loadCards(
            JsonNode registry,
            GameDefinitionRegistry<UnitDefinition> units,
            GameDefinitionRegistry<AttackDefinition> attacks,
            GameDefinitionRegistry<SkillDefinition> skills) {
        return createDefinitions(registry, node -> factory.createCard(node, units, attacks, skills));
    }

    private static void requireEmptyUnsupportedRegistry(JsonNode registry, String file, String kind)
            throws IOException {
        if (!registry.isArray()) {
            throw new IOException(file + ": expected a JSON array.");
        }
        if (!registry.isEmpty()) {
            throw new IOException(file + ": non-empty " + kind + " definitions are not supported by this runtime loader.");
        }
    }

    private static JsonNode readJson(Path file) throws IOException {
        try {
            return OBJECT_MAPPER.readTree(file.toFile());
        } catch (JsonProcessingException exception) {
            throw new IOException(file.getFileName() + ": invalid JSON: " + exception.getOriginalMessage(), exception);
        }
    }

    private static <T extends GameDefinition> List<T> createDefinitions(
            JsonNode registry, JsonNodeFactory<T> nodeFactory) {
        if (registry == null || !registry.isArray()) {
            throw new IllegalArgumentException("Expected a JSON array of definitions.");
        }
        List<T> definitions = new ArrayList<>();
        for (JsonNode node : registry) {
            definitions.add(nodeFactory.create(node));
        }
        return List.copyOf(definitions);
    }

    private static <T extends GameDefinition> GameDefinitionRegistry<T> createDefinitionRegistry(List<T> definitions) {
        return new GameDefinitionRegistry<>(definitions);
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

    @FunctionalInterface
    private interface JsonNodeFactory<T extends GameDefinition> {
        T create(JsonNode node);
    }
}
