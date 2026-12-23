package com.github.ezplugins.ezskills.skill;

import com.github.ezframework.jaloquent.model.Model;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

/**
 * Jaloquent {@link Model} representing one player's skill data as a flat row.
 *
 * <p>Column layout (one per skill type):</p>
 * <ul>
 *   <li>{@code woodcutting_level}, {@code woodcutting_experience}</li>
 *   <li>{@code mining_level}, {@code mining_experience}</li>
 *   <li>{@code fishing_level}, {@code fishing_experience}</li>
 *   <li>{@code fighting_level}, {@code fighting_experience}</li>
 *   <li>{@code acrobatics_level}, {@code acrobatics_experience}</li>
 *   <li>Custom skills follow the same {@code <name>_level} / {@code <name>_experience} pattern.</li>
 * </ul>
 *
 * <p>The model {@code id} is the player's UUID string.</p>
 */
public final class SkillProfileModel extends Model {

    public SkillProfileModel(@NotNull String id) {
        super(id);
    }

    // -------------------------------------------------------------------------
    // Conversion helpers
    // -------------------------------------------------------------------------

    /**
     * Creates a {@link SkillProfileModel} populated from the given {@link SkillProfile},
     * including any custom skills stored in the profile.
     *
     * @param playerId the player UUID
     * @param profile  the profile to read from
     * @return the new model
     */
    @NotNull
    public static SkillProfileModel fromSkillProfile(@NotNull UUID playerId,
                                                     @NotNull SkillProfile profile) {
        final SkillProfileModel model = new SkillProfileModel(playerId.toString());
        for (SkillType type : SkillType.values()) {
            final String prefix = type.name().toLowerCase(java.util.Locale.ROOT);
            final SkillProgress progress = profile.getProgress(type);
            model.set(prefix + "_level", progress.getLevel());
            model.set(prefix + "_experience", progress.getExperience());
        }
        final StringBuilder custom = new StringBuilder();
        for (var entry : profile.getAllCustom().entrySet()) {
            final String name = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                    entry.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            custom.append(name).append(':').append(entry.getValue().getLevel())
                    .append(':').append(entry.getValue().getExperience()).append(';');
        }
        model.set("custom_skills", custom.toString());
        model.set("ability_loadouts", LoadoutCodec.encode(profile.getAbilityLoadouts()));
        return model;
    }

    /**
     * Converts this model back into a {@link SkillProfile}, also restoring progress
     * for all custom skills provided by the registry.
     *
     * @param customSkillNames upper-case names of all registered custom skills
     * @return the reconstructed profile
     */
    @NotNull
    public SkillProfile toSkillProfile(@NotNull List<String> customSkillNames) {
        final SkillProfile profile = new SkillProfile();
        for (SkillType type : SkillType.values()) {
            final String prefix = type.name().toLowerCase(java.util.Locale.ROOT);
            final SkillProgress progress = profile.getProgress(type);
            progress.setLevel(getAs(prefix + "_level", Integer.class, 1));
            progress.setExperience(getAs(prefix + "_experience", Double.class, 0.0));
        }
        final java.util.Map<String, String[]> custom = new java.util.HashMap<>();
        final String encoded = getAs("custom_skills", String.class, "");
        for (String entry : encoded.split(";")) {
            final String[] parts = entry.split(":", -1);
            if (parts.length == 3) {
                try {
                    final String name = new String(java.util.Base64.getUrlDecoder().decode(parts[0]),
                            java.nio.charset.StandardCharsets.UTF_8);
                    custom.put(name.toUpperCase(java.util.Locale.ROOT), parts);
                }
                catch (IllegalArgumentException ignored) {
                    // Ignore malformed stored entries.
                }
            }
        }
        for (String skillName : customSkillNames) {
            final String prefix = skillName.toLowerCase(java.util.Locale.ROOT);
            final SkillProgress progress = profile.getCustomProgress(skillName);
            final String[] parts = custom.get(skillName.toUpperCase(java.util.Locale.ROOT));
            if (parts != null) {
                try {
                    progress.setLevel(Math.max(1, Integer.parseInt(parts[1])));
                    final double xp = Double.parseDouble(parts[2]);
                    progress.setExperience(Double.isFinite(xp) ? Math.max(0, xp) : 0);
                    continue;
                }
                catch (NumberFormatException ignored) {
                    // Fall back to the legacy columns.
                }
            }
            progress.setLevel(getAs(prefix + "_level", Integer.class, 1));
            progress.setExperience(getAs(prefix + "_experience", Double.class, 0.0));
        }
        LoadoutCodec.decode(getAs("ability_loadouts", String.class, ""), profile.getAbilityLoadouts());
        return profile;
    }

    /**
     * Converts this model back into a {@link SkillProfile} for built-in skills only.
     *
     * @return the reconstructed profile
     */
    @NotNull
    public SkillProfile toSkillProfile() {
        return toSkillProfile(List.of());
    }

}
