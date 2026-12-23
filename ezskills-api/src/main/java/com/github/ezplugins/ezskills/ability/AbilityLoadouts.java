package com.github.ezplugins.ezskills.ability;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** Saved ability combinations for one player. Mutate through the EzSkills API to persist changes. */
public final class AbilityLoadouts {

    private final Map<String, List<String>> loadouts = new LinkedHashMap<>();

    private String selected;

    /**
     * Returns an immutable snapshot of the saved combinations.
     *
     * @return immutable combinations
     */
    public synchronized Map<String, List<String>> getAll() {
        return Map.copyOf(loadouts);
    }

    /**
     * Returns the selected combination name, or null when all unlocked abilities are available.
     *
     * @return selected name or null
     */
    @Nullable
    public synchronized String getSelected() {
        return selected;
    }

    /**
     * Stores a combination. Names are case-insensitive.
     *
     * @param name combination name
     * @param abilities ability identifiers
     */
    public synchronized void put(String name, List<String> abilities) {
        loadouts.put(name.toLowerCase(Locale.ROOT), List.copyOf(abilities));
    }

    /**
     * Selects an existing combination.
     *
     * @param name combination name
     * @return whether the combination exists
     */
    public synchronized boolean select(String name) {
        final String key = name.toLowerCase(Locale.ROOT);
        if (!loadouts.containsKey(key)) {
            return false;
        }
        selected = key;
        return true;
    }

    /**
     * Deletes a combination and clears the selection if needed.
     *
     * @param name combination name
     * @return whether the combination existed
     */
    public synchronized boolean delete(String name) {
        final String key = name.toLowerCase(Locale.ROOT);
        if (loadouts.remove(key) == null) {
            return false;
        }
        if (key.equals(selected)) {
            selected = null;
        }
        return true;
    }

    /** Clears the selection while retaining saved combinations. */
    public synchronized void clearSelection() {
        selected = null;
    }
}
