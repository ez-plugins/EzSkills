package com.github.ezplugins.ezskills.leaderboard;

import com.github.ezplugins.ezskills.api.LeaderboardEntry;
import com.github.ezplugins.ezskills.skill.SkillDefinitionRegistry;
import com.github.ezplugins.ezskills.skill.SkillManager;
import com.github.ezplugins.ezskills.skill.SkillProfileModel;
import com.github.ezplugins.ezskills.skill.SkillType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Shares a short-lived, asynchronously built ranking snapshot between commands and integrations. */
public final class LeaderboardService {

    private static final long CACHE_NANOS = TimeUnit.SECONDS.toNanos(30);

    private final SkillManager skills;

    private final SkillDefinitionRegistry definitions;

    private CompletableFuture<Map<String, List<LeaderboardEntry>>> snapshot;

    private long refreshedAt;

    private List<String> cachedDefinitions = List.of();

    public LeaderboardService(SkillManager skills, SkillDefinitionRegistry definitions) {
        this.skills = skills;
        this.definitions = definitions;
    }

    /** Discards the cached snapshot for the next request. */
    public synchronized void invalidate() {
        snapshot = null;
    }

    /**
     * Returns an immutable ranking. A null skill selects the global ranking.
     *
     * @param skillName registered skill name or null
     * @param limit maximum entries, from 1 to 100
     * @return the asynchronous result
     */
    public synchronized CompletableFuture<List<LeaderboardEntry>> get(String skillName, int limit) {
        if (limit < 1 || limit > 100) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Limit must be 1-100"));
        }
        final String key = skillName == null ? "" : skillName.toUpperCase(Locale.ROOT);
        if (!key.isEmpty() && SkillType.fromString(key) == null && !definitions.isRegistered(key)) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Unknown skill: " + skillName));
        }
        final long now = System.nanoTime();
        final List<String> custom = definitions.getNames();
        if (snapshot == null || !cachedDefinitions.equals(custom) || snapshot.isCompletedExceptionally()
                || (snapshot.isDone() && now - refreshedAt >= CACHE_NANOS)) {
            cachedDefinitions = custom;
            refreshedAt = now;
            snapshot = skills.readAllProfiles().thenApplyAsync(rows -> rank(rows, custom));
        }
        return snapshot.thenApply(rankings -> {
            final List<LeaderboardEntry> entries = rankings.getOrDefault(key, List.of());
            return List.copyOf(entries.subList(0, Math.min(limit, entries.size())));
        });
    }

    /**
     * Builds all rankings from detached storage snapshots.
     *
     * @param rows detached profiles
     * @param custom registered custom skill names
     * @return immutable rankings
     */
    static Map<String, List<LeaderboardEntry>> rank(List<SkillProfileModel> rows, List<String> custom) {
        final Map<String, List<LeaderboardEntry>> rankings = new HashMap<>();
        rankings.put("", new ArrayList<>());
        final List<String> names = new ArrayList<>();
        for (SkillType type : SkillType.values()) {
            names.add(type.name());
        }
        names.addAll(custom);
        names.forEach(name -> rankings.put(name, new ArrayList<>()));
        for (SkillProfileModel row : rows) {
            final UUID id;
            try {
                id = UUID.fromString(row.getId());
            }
            catch (IllegalArgumentException ignored) {
                continue;
            }
            final var profile = row.toSkillProfile(custom);
            long total = 0;
            double xp = 0;
            for (String name : names) {
                final SkillType type = SkillType.fromString(name);
                final var progress = type == null ? profile.getCustomProgress(name) : profile.getProgress(type);
                rankings.get(name).add(new LeaderboardEntry(id, progress.getLevel(), progress.getExperience()));
                total += progress.getLevel();
                xp += progress.getExperience();
            }
            rankings.get("").add(new LeaderboardEntry(id, total, xp));
        }
        final Comparator<LeaderboardEntry> order = Comparator.comparingLong(LeaderboardEntry::score).reversed()
                .thenComparing(Comparator.comparingDouble(LeaderboardEntry::experience).reversed())
                .thenComparing(entry -> entry.playerId().toString());
        rankings.replaceAll((key, entries) -> {
            entries.sort(order);
            return List.copyOf(entries);
        });
        return Map.copyOf(rankings);
    }
}
