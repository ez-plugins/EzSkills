package com.github.ezplugins.ezskills.api;

import java.util.UUID;

/**
 * An immutable leaderboard result. Score is the skill level or the sum of
 * registered skill levels for a global ranking. Experience breaks score ties.
 *
 * @param playerId player UUID
 * @param score level or total levels
 * @param experience current XP or sum of current XP
 */
public record LeaderboardEntry(UUID playerId, long score, double experience) {
}
