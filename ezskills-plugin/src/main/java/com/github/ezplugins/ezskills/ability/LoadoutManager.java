package com.github.ezplugins.ezskills.ability;

import com.github.ezplugins.ezskills.config.ConfigManager;
import com.github.ezplugins.ezskills.skill.SkillDefinitionRegistry;
import com.github.ezplugins.ezskills.skill.SkillManager;
import com.github.ezplugins.ezskills.skill.SkillType;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Validates and persists player ability combinations on the player's owning scheduler. */
public final class LoadoutManager {

    private final JavaPlugin plugin;

    private final SkillManager skills;

    private final AbilityManager abilities;

    private final AbilityDefinitionRegistry definitions;

    private final ConfigManager config;

    private final SkillDefinitionRegistry skillDefinitions;

    public LoadoutManager(JavaPlugin plugin, SkillManager skills, AbilityManager abilities,
                          AbilityDefinitionRegistry definitions, ConfigManager config,
                          SkillDefinitionRegistry skillDefinitions) {
        this.plugin = plugin;
        this.skills = skills;
        this.abilities = abilities;
        this.definitions = definitions;
        this.config = config;
        this.skillDefinitions = skillDefinitions;
    }

    /**
     * Checks a registered ability's skill requirement.
     *
     * @param id player UUID
     * @param name ability identifier
     * @return whether the ability is unlocked
     */
    public boolean unlocked(UUID id, String name) {
        final AbilityDefinition definition = definitions.find(name);
        if (definition == null) {
            return false;
        }
        final String skill = definition.getSkillName();
        if (skill == null) {
            return true;
        }
        final int required = Math.max(1, definition.getRequiredSkillLevel());
        final var profile = skills.getCachedProfile(id);
        if (profile == null) {
            return false;
        }
        synchronized (profile) {
            final SkillType type = SkillType.fromString(skill);
            if (type != null) {
                return profile.getProgress(type).getLevel() >= required;
            }
            return skillDefinitions.isRegistered(skill) && profile.getCustomProgress(skill).getLevel() >= required;
        }
    }

    /**
     * Checks both unlock requirements and the selected combination.
     *
     * @param id player UUID
     * @param name ability identifier
     * @return whether the ability is available
     */
    public boolean equipped(UUID id, String name) {
        if (!unlocked(id, name)) {
            return false;
        }
        final var profile = skills.getCachedProfile(id);
        if (profile == null) {
            return false;
        }
        final var loadouts = profile.getAbilityLoadouts();
        synchronized (loadouts) {
            final String selected = loadouts.getSelected();
            return selected == null || loadouts.getAll().getOrDefault(selected, List.of()).stream()
                    .anyMatch(name::equalsIgnoreCase);
        }
    }

    /**
     * Returns saved combinations for a loaded player.
     *
     * @param id player UUID
     * @return immutable combinations
     */
    public Map<String, List<String>> get(UUID id) {
        final var profile = skills.getCachedProfile(id);
        return profile == null ? Map.of() : profile.getAbilityLoadouts().getAll();
    }

    /**
     * Returns the selected combination for a loaded player.
     *
     * @param id player UUID
     * @return selected name or null
     */
    public String selected(UUID id) {
        final var profile = skills.getCachedProfile(id);
        return profile == null ? null : profile.getAbilityLoadouts().getSelected();
    }

    /**
     * Saves a validated combination.
     *
     * @param id player UUID
     * @param name combination name
     * @param requested ability identifiers
     * @return future indicating success
     */
    public CompletableFuture<Boolean> save(UUID id, String name, List<String> requested) {
        final List<String> copy = List.copyOf(requested);
        return mutate(id, () -> {
            if (!name.matches("[a-zA-Z0-9_-]{1,32}")) {
                return false;
            }
            final var loadouts = skills.getCachedProfile(id).getAbilityLoadouts();
            final int max = Math.max(1, Math.min(50, config.getMainConfig()
                    .getInt("ability-loadouts.max-loadouts", 5)));
            if (!loadouts.getAll().containsKey(name.toLowerCase(Locale.ROOT)) && loadouts.getAll().size() >= max) {
                return false;
            }
            final int slots = Math.max(1, Math.min(10, config.getMainConfig()
                    .getInt("ability-loadouts.max-abilities", 3)));
            if (copy.isEmpty() || copy.size() > slots) {
                return false;
            }
            final var canonical = new LinkedHashSet<String>();
            for (String ability : copy) {
                final AbilityDefinition definition = definitions.find(ability);
                if (definition == null || definition.getName().length() > 64 || !unlocked(id, ability)
                        || !canonical.add(
                        definition.getName().toUpperCase(Locale.ROOT))) {
                    return false;
                }
            }
            loadouts.put(name, new ArrayList<>(canonical));
            return true;
        });
    }

    /**
     * Selects a saved combination after rechecking unlocks.
     *
     * @param id player UUID
     * @param name combination name
     * @return future indicating success
     */
    public CompletableFuture<Boolean> select(UUID id, String name) {
        return mutate(id, () -> {
            final var loadouts = skills.getCachedProfile(id).getAbilityLoadouts();
            final var list = loadouts.getAll().get(name.toLowerCase(Locale.ROOT));
            return list != null && list.stream().allMatch(ability -> unlocked(id, ability)) && loadouts.select(name);
        });
    }

    /**
     * Deletes a saved combination.
     *
     * @param id player UUID
     * @param name combination name
     * @return future indicating success
     */
    public CompletableFuture<Boolean> delete(UUID id, String name) {
        return mutate(id, () -> skills.getCachedProfile(id).getAbilityLoadouts().delete(name));
    }

    /**
     * Clears the selection while retaining saved combinations.
     *
     * @param id player UUID
     * @return future indicating success
     */
    public CompletableFuture<Boolean> clear(UUID id) {
        return mutate(id, () -> {
            skills.getCachedProfile(id).getAbilityLoadouts().clearSelection();
            return true;
        });
    }

    private CompletableFuture<Boolean> mutate(UUID id, Supplier<Boolean> action) {
        final Player player = Bukkit.getPlayer(id);
        if (player == null) {
            return CompletableFuture.completedFuture(false);
        }
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        final Runnable run = () -> {
            try {
                if (skills.getCachedProfile(id) == null) {
                    result.complete(false);
                    return;
                }
                final boolean changed = action.get();
                if (changed) {
                    abilities.clearDisallowed(player, name -> equipped(id, name));
                    skills.saveProfile(id);
                }
                result.complete(changed);
            }
            catch (RuntimeException e) {
                result.completeExceptionally(e);
            }
        };
        if (Bukkit.isOwnedByCurrentRegion(player)) {
            run.run();
        }
        else {
            final var task = player.getScheduler().run(plugin, scheduled -> run.run(), () -> result.complete(false));
            if (task == null) {
                result.complete(false);
            }
        }
        return result;
    }
}
