package com.cardchess.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Manifest metadata identifying a converted game-data dataset.
 */
public final class GameDataVersionInfo {
    static final String SCHEMA_VERSION = "1";
    static final String CONVERTER_VERSION = "1.0.0";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String datasetId;
    private final String schemaVersion;
    private final String converterVersion;
    private final Map<String, String> workbooks;
    private final String datasetHash;

    GameDataVersionInfo(
            String datasetId,
            String schemaVersion,
            String converterVersion,
            Map<String, String> workbooks,
            String datasetHash) {
        this.datasetId = Objects.requireNonNull(datasetId, "datasetId");
        this.schemaVersion = Objects.requireNonNull(schemaVersion, "schemaVersion");
        this.converterVersion = Objects.requireNonNull(converterVersion, "converterVersion");
        this.workbooks = Map.copyOf(Objects.requireNonNull(workbooks, "workbooks"));
        this.datasetHash = Objects.requireNonNull(datasetHash, "datasetHash");
    }

    static GameDataVersionInfo fromWorkbooks(String datasetId, Path workbookDirectory) throws IOException {
        Objects.requireNonNull(datasetId, "datasetId");
        Objects.requireNonNull(workbookDirectory, "workbookDirectory");
        if (datasetId.isBlank()) {
            throw new IllegalArgumentException("Dataset ID must not be blank.");
        }

        Map<String, String> workbookHashes = new TreeMap<>(String::compareTo);
        for (GameDataSchema.WorkbookSchema schema : GameDataSchema.WORKBOOKS) {
            Path workbook = workbookDirectory.resolve(schema.fileName());
            if (!Files.isRegularFile(workbook)) {
                throw new IOException(schema.fileName() + ": required workbook is missing or is not a regular file.");
            }
            workbookHashes.put(schema.fileName(), hashFile(workbook));
        }

        return new GameDataVersionInfo(
                datasetId,
                SCHEMA_VERSION,
                CONVERTER_VERSION,
                workbookHashes,
                calculateDatasetHash(SCHEMA_VERSION, CONVERTER_VERSION, workbookHashes));
    }

    static GameDataVersionInfo read(Path manifestPath) throws IOException {
        Objects.requireNonNull(manifestPath, "manifestPath");
        JsonNode manifest = OBJECT_MAPPER.readTree(manifestPath.toFile());
        if (manifest == null || !manifest.isObject()) {
            throw new IOException("manifest.json: expected a JSON object.");
        }

        String datasetId = requiredText(manifest, "datasetId", manifestPath);
        String schemaVersion = requiredText(manifest, "schemaVersion", manifestPath);
        String converterVersion = requiredText(manifest, "converterVersion", manifestPath);
        String datasetHash = requiredText(manifest, "datasetHash", manifestPath);
        JsonNode workbookNode = manifest.get("workbooks");
        if (workbookNode == null || !workbookNode.isObject()) {
            throw new IOException("manifest.json: 'workbooks' must be an object.");
        }

        Map<String, String> workbookHashes = new TreeMap<>(String::compareTo);
        var workbookFields = workbookNode.fields();
        while (workbookFields.hasNext()) {
            Map.Entry<String, JsonNode> field = workbookFields.next();
            if (!field.getValue().isTextual()) {
                throw new IOException("manifest.json: workbook hash for '" + field.getKey() + "' must be a string.");
            }
            workbookHashes.put(field.getKey(), field.getValue().textValue());
        }

        return new GameDataVersionInfo(datasetId, schemaVersion, converterVersion, workbookHashes, datasetHash);
    }

    static String calculateDatasetHash(
            String schemaVersion, String converterVersion, Map<String, String> workbookHashes) {
        Objects.requireNonNull(schemaVersion, "schemaVersion");
        Objects.requireNonNull(converterVersion, "converterVersion");
        Objects.requireNonNull(workbookHashes, "workbookHashes");

        StringBuilder canonical = new StringBuilder()
                .append("schemaVersion\t").append(schemaVersion).append('\n')
                .append("converterVersion\t").append(converterVersion).append('\n');
        workbookHashes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(String::compareTo))
                .forEach(entry -> canonical
                        .append(entry.getKey())
                        .append('\t')
                        .append(entry.getValue())
                        .append('\n'));

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(canonical.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    void write(Path manifestPath) throws IOException {
        Objects.requireNonNull(manifestPath, "manifestPath");
        OBJECT_MAPPER.writeValue(manifestPath.toFile(), this);
    }

    /**
     * Returns the dataset identifier.
     *
     * @return dataset identifier
     */
    public String getDatasetId() {
        return datasetId;
    }

    /**
     * Returns the manifest schema version.
     *
     * @return schema version
     */
    public String getSchemaVersion() {
        return schemaVersion;
    }

    /**
     * Returns the converter version.
     *
     * @return converter version
     */
    public String getConverterVersion() {
        return converterVersion;
    }

    /**
     * Returns the source workbook hashes.
     *
     * @return immutable mapping from workbook filename to SHA-256 digest
     */
    public Map<String, String> getWorkbooks() {
        return workbooks;
    }

    /**
     * Returns the canonical dataset hash.
     *
     * @return dataset hash
     */
    public String getDatasetHash() {
        return datasetHash;
    }

    private static String hashFile(Path file) throws IOException {
        try (InputStream input = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                digest.update(buffer, 0, count);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    private static String requiredText(JsonNode object, String field, Path manifestPath) throws IOException {
        JsonNode value = object.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank()) {
            throw new IOException(manifestPath.getFileName() + ": '" + field + "' must be a nonblank string.");
        }
        return value.textValue();
    }
}
