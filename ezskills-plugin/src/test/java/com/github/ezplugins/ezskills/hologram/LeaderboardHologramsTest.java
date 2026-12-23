package com.github.ezplugins.ezskills.hologram;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LeaderboardHologramsTest {

    @Test
    void convertsSecondsToTicksWithMinimum() {
        assertEquals(600L, LeaderboardHolograms.updateIntervalTicks(30));
        assertEquals(100L, LeaderboardHolograms.updateIntervalTicks(5));
        assertEquals(20L, LeaderboardHolograms.updateIntervalTicks(0));
        assertEquals(20L, LeaderboardHolograms.updateIntervalTicks(-10));
        assertEquals(42_949_672_940L, LeaderboardHolograms.updateIntervalTicks(Integer.MAX_VALUE));
    }
}
