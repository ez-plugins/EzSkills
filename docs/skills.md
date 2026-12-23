---
layout: default
title: Skills
parent: Server Owners
nav_order: 4
---

# Skills

EzSkills includes Woodcutting, Mining, Fishing, Fighting and Acrobatics. Integrations can register additional skills through the API.

XP is awarded by integrations that report gameplay actions. Configure each skill's XP curve in `skills.yml`. XP required to advance from level n is `xp-base × xp-multiplier^(n-1)`, up to the configured maximum level.

Use `/skills` to view progress and `/skilltop <skill>` to view rankings. See [Configuration](configuration) for per-plugin XP controls.
