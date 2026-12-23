package com.github.ezplugins.ezskills.leaderboard;

import com.github.ezplugins.ezskills.skill.SkillProfile;
import com.github.ezplugins.ezskills.skill.SkillProfileModel;
import com.github.ezplugins.ezskills.skill.SkillType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LeaderboardServiceTest {

    @Test
    void ranksBuiltInCustomAndGlobalSkills() {
        final UUID first = new UUID(0, 1);
        final UUID second = new UUID(0, 2);
        final SkillProfile a = new SkillProfile();
        a.getProgress(SkillType.MINING).setLevel(8);
        a.getCustomProgress("ALCHEMY").setLevel(3);
        final SkillProfile b = new SkillProfile();
        b.getProgress(SkillType.MINING).setLevel(4);
        b.getCustomProgress("ALCHEMY").setLevel(12);
        final var rankings = LeaderboardService.rank(List.of(
                SkillProfileModel.fromSkillProfile(first, a),
                SkillProfileModel.fromSkillProfile(second, b)), List.of("ALCHEMY"));

        assertEquals(first, rankings.get("MINING").get(0).playerId());
        assertEquals(second, rankings.get("ALCHEMY").get(0).playerId());
        assertEquals(second, rankings.get("").get(0).playerId());
        assertEquals(20, rankings.get("").get(0).score());
    }

    @Test
    void breaksTiesByExperienceThenUuid() {
        final UUID first = new UUID(0, 1);
        final UUID second = new UUID(0, 2);
        final UUID third = new UUID(0, 3);
        final SkillProfile a = new SkillProfile();
        final SkillProfile b = new SkillProfile();
        final SkillProfile c = new SkillProfile();
        c.getProgress(SkillType.MINING).setExperience(5);
        final var ranking = LeaderboardService.rank(List.of(
                SkillProfileModel.fromSkillProfile(second, b),
                SkillProfileModel.fromSkillProfile(third, c),
                SkillProfileModel.fromSkillProfile(first, a)), List.of()).get("MINING");
        assertEquals(List.of(third, first, second), ranking.stream().map(entry -> entry.playerId()).toList());
    }

    @Test
    void customSkillsRoundTrip() {
        final SkillProfile profile = new SkillProfile();
        profile.getCustomProgress("ALCHEMY").setLevel(7);
        profile.getCustomProgress("ALCHEMY").setExperience(12.5);
        final var loaded = SkillProfileModel.fromSkillProfile(new UUID(0, 1), profile)
                .toSkillProfile(List.of("ALCHEMY"));
        assertEquals(7, loaded.getCustomProgress("ALCHEMY").getLevel());
        assertEquals(12.5, loaded.getCustomProgress("ALCHEMY").getExperience());
    }
}
