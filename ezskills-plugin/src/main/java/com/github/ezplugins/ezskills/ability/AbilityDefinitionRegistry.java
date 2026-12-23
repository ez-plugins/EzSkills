package com.github.ezplugins.ezskills.ability;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.jetbrains.annotations.NotNull;

/**
 * Holds all {@link AbilityDefinition}s registered with EzSkills, both built-in and custom.
 *
 * <p>Built-in definitions are registered automatically during plugin startup via
 * {@link #registerBuiltIns()}. External plugins may add their own definitions via
 * {@link #register(AbilityDefinition)}.</p>
 *
 * <p>This class is thread-safe.</p>
 */
public final class AbilityDefinitionRegistry {

    /** Thread-safe, ordered list of all registered definitions. */
    private final List<AbilityDefinition> definitions = new CopyOnWriteArrayList<>();

    private final java.util.Map<String, String> sources = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Registers a {@link BuiltInAbilityDefinition} for every {@link AbilityType} enum constant.
     *
     * <p>Safe to call again after a reload — existing built-in entries are replaced.</p>
     */
    public void registerBuiltIns() {
        for (final AbilityType type : AbilityType.values()) {
            register(BuiltInAbilityDefinition.of(type));
        }
    }

    /**
     * Registers a custom {@link AbilityDefinition}.
     *
     * <p>If an ability with the same name (case-insensitive) already exists it is replaced to
     * prevent duplicates in the GUI.</p>
     *
     * @param definition the definition to register
     */
    public synchronized void register(@NotNull final AbilityDefinition definition) {
        sources.remove(definition.getName().toUpperCase(java.util.Locale.ROOT));
        definitions.removeIf(d -> d.getName().equalsIgnoreCase(definition.getName()));
        definitions.add(definition);
    }

    /**
     * Registers an ability with its owning plugin name.
     *
     * @param source plugin name
     * @param definition ability definition
     */
    public synchronized void register(String source, AbilityDefinition definition) {
        register(definition);
        sources.put(definition.getName().toUpperCase(java.util.Locale.ROOT), source);
    }

    /**
     * Finds a registered ability.
     *
     * @param name ability identifier
     * @return definition or null
     */
    public AbilityDefinition find(String name) {
        return definitions.stream().filter(d -> d.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    /**
     * Returns the source plugin name if supplied at registration.
     *
     * @param name ability identifier
     * @return plugin name or null
     */
    public String source(String name) {
        return sources.get(name.toUpperCase(java.util.Locale.ROOT));
    }

    /**
     * Returns an unmodifiable view of all registered definitions in registration order.
     *
     * @return unmodifiable list of definitions
     */
    @NotNull
    public List<AbilityDefinition> getAll() {
        return Collections.unmodifiableList(definitions);
    }

    /**
     * Returns all registered ability names (upper-case) for tab completion.
     *
     * @return list of ability names
     */
    @NotNull
    public List<String> getNames() {
        return definitions.stream()
                .map(AbilityDefinition::getName)
                .toList();
    }
}
