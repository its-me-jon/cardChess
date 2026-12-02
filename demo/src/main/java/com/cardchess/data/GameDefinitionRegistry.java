package com.cardchess.data;

import com.cardchess.model.GameDefinition;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable lookup registry for game definitions.
 *
 * @param <T> registered definition type
 */
public final class GameDefinitionRegistry<T extends GameDefinition> {
    private final Map<String, T> definitionsById;
    private final Map<String, T> definitionsByIdentifier;

    /**
     * Creates a registry indexed by both definition ID and identifier.
     *
     * @param definitions definitions to register
     * @throws IllegalArgumentException if the list contains nulls or duplicate keys
     */
    public GameDefinitionRegistry(List<T> definitions) {
        Objects.requireNonNull(definitions, "definitions");
        Map<String, T> byId = new HashMap<>();
        Map<String, T> byIdentifier = new HashMap<>();
        for (T definition : definitions) {
            if (definition == null) {
                throw new IllegalArgumentException("Definition registry must not contain null definitions.");
            }
            if (byId.putIfAbsent(definition.getId(), definition) != null) {
                throw new IllegalArgumentException("Duplicate definition ID '" + definition.getId() + "'.");
            }
            if (byIdentifier.putIfAbsent(definition.getIdentifier(), definition) != null) {
                throw new IllegalArgumentException(
                        "Duplicate definition identifier '" + definition.getIdentifier() + "'.");
            }
        }
        definitionsById = Map.copyOf(byId);
        definitionsByIdentifier = Map.copyOf(byIdentifier);
    }

    /**
     * Returns a definition by its stable ID.
     *
     * @param id definition ID
     * @return matching definition
     * @throws IllegalArgumentException if no definition has the ID
     */
    public T getById(String id) {
        T definition = definitionsById.get(Objects.requireNonNull(id, "id"));
        if (definition == null) {
            throw new IllegalArgumentException("No definition with ID '" + id + "'.");
        }
        return definition;
    }

    /**
     * Returns a definition by its machine-readable identifier.
     *
     * @param identifier definition identifier
     * @return matching definition
     * @throws IllegalArgumentException if no definition has the identifier
     */
    public T getByIdentifier(String identifier) {
        T definition = definitionsByIdentifier.get(Objects.requireNonNull(identifier, "identifier"));
        if (definition == null) {
            throw new IllegalArgumentException("No definition with identifier '" + identifier + "'.");
        }
        return definition;
    }

    /**
     * Returns all registered definitions.
     *
     * @return an unmodifiable collection of definitions
     */
    public Collection<T> getAll() {
        return definitionsById.values();
    }
}
