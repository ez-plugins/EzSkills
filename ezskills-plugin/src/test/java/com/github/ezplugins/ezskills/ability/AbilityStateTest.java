package com.github.ezplugins.ezskills.ability;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class AbilityStateTest {

    @Test
    void activationAndClearInvalidatePreviousTasks() {
        AbilityState state = new AbilityState();
        state.setActiveDurationTicks(100);
        long first = state.getRevision();
        assertTrue(state.isActive());
        state.setActiveDurationTicks(100);
        assertNotEquals(first, state.getRevision());
        long second = state.getRevision();
        state.clear();
        assertNotEquals(second, state.getRevision());
        assertFalse(state.isActive());
    }

    @Test
    void preparationExpiresWithoutScheduledCleanup() {
        AbilityState state = new AbilityState();
        state.setPreparedAt(Instant.now().minusSeconds(10));
        assertFalse(state.isPrepared(1000));
    }
}
