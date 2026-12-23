package com.github.ezplugins.ezskills.skill;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadoutCodecTest {

    @Test
    void persistsSelectionsAndCombinations() {
        final SkillProfile profile = new SkillProfile();
        profile.getAbilityLoadouts().put("Mining", List.of("MINE_SPEED", "ORE_VISION"));
        profile.getAbilityLoadouts().put("Trees", List.of("TREE_FELLER"));
        assertTrue(profile.getAbilityLoadouts().select("MINING"));

        final var restored = SkillProfileModel.fromSkillProfile(new UUID(0, 1), profile)
                .toSkillProfile(List.of()).getAbilityLoadouts();
        assertEquals(Map.of("mining", List.of("MINE_SPEED", "ORE_VISION"),
                "trees", List.of("TREE_FELLER")), restored.getAll());
        assertEquals("mining", restored.getSelected());
        assertTrue(restored.delete("Mining"));
        assertNull(restored.getSelected());
        assertFalse(restored.select("missing"));
    }

    @Test
    void oldOrMalformedDataLeavesDefaults() {
        final var loadouts = new SkillProfile().getAbilityLoadouts();
        LoadoutCodec.decode("invalid!", loadouts);
        assertTrue(loadouts.getAll().isEmpty());
        assertNull(loadouts.getSelected());
    }
}
