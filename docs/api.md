---
layout: default
title: API Reference
parent: Developer Docs
nav_order: 2
---

# API Reference

Use the static `EzSkillsAPI` facade from the `ezskills-api` artifact. See [Getting Started](getting_started) for dependency setup.

- [Skills API](api/skills) covers XP, levels and custom skills.
- [Abilities API](api/abilities) covers registration, lifecycle and saved loadouts.
- [Events](api/events) describes progression and ability events.

## Leaderboards

```java
EzSkillsAPI.getLeaderboard("MINING", 10).thenAccept(entries -> {
    // LeaderboardEntry provides playerId(), score() and experience().
});
```

Pass null for the global ranking. Limits range from 1 to 100. Invalid arguments produce a failed future. Both storage backends include offline players.

## Threading

Player mutations are dispatched to the player's owning scheduler when needed. API futures may complete on a worker or player thread. Schedule world and player operations on the appropriate Folia scheduler. Avoid directly mutating live profile objects.
