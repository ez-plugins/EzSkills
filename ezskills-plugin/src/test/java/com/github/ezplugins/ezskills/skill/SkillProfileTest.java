package com.github.ezplugins.ezskills.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SkillProfileTest {

    @Test
    void initializesBuiltInSkills() {
        SkillProfile profile = new SkillProfile();
        for (SkillType type : SkillType.values()) {
            assertEquals(1, profile.getProgress(type).getLevel());
            assertEquals(0.0, profile.getProgress(type).getExperience());
        }
    }

    @Test
    void customNamesShareProgressAndSnapshotsRemainIndependent() {
        SkillProfile profile = new SkillProfile();
        SkillProgress progress = profile.getCustomProgress("FishingExtra");
        assertSame(progress, profile.getCustomProgress("FISHINGEXTRA"));
        progress.setLevel(7);
        SkillProfileModel snapshot = SkillProfileModel.fromSkillProfile(UUID.randomUUID(), profile);
        progress.setLevel(9);
        assertEquals(7, snapshot.toSkillProfile(java.util.List.of("FISHINGEXTRA"))
                .getCustomProgress("FishingExtra").getLevel());
    }
}
