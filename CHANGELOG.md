# Changelog

All notable changes to EzSkills are documented here.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

---

## [2.1.0] - 2026-10-10

### Added
- Saved ability loadouts with unlock requirements, configurable limits and player commands.
- API registration with source plugin tracking and asynchronous loadout management.
- Global and per-skill leaderboards for YAML and MySQL, with optional native or DecentHolograms displays.
- Optional action bar, boss bar and XP progress displays with a session toggle.

### Changed
- Updated the Paper API target to 26.4.1 and added Folia scheduler support.
- Hologram refresh intervals are configurable and default to 30 seconds.

### Upgrade notes
- Java 25 is required. Spigot alone is unsupported.
- MySQL adds an `ability_loadouts` column automatically. Existing installations may also need the `custom_skills` column. Back up the database and grant ALTER permission for the migration.
- Players without a selected loadout retain access to all unlocked abilities.

---

## [2.0.3] - 2026-05-08

### Fixed
- JitPack build: remove invalid `build:` key from `jitpack.yml`, switch compiler config to `source`/`target` properties

---

## [2.0.2] - 2026-05-08

### Fixed
- JitPack build: use array syntax for `jdk` in `jitpack.yml` (`- openjdk25`)

---

## [2.0.1] - 2026-05-08

### Fixed
- JitPack build: skip checkstyle during `mvn install`, bump `maven-compiler-plugin` to 3.14.0 for Java 25 support

---

## [2.0.0] - 2026-05-08

### Added
- **Acrobatics skill** — tracks XP earned from jumping, falling, and sprinting (`ACROBATICS` enum constant, Feather GUI icon, `xp-base: 80.0`, `xp-multiplier: 1.4`, `max-level: 100`)
- **Custom skills API** — third-party plugins can now register their own skills at runtime via `SkillDefinition` and `EzSkillsAPI.registerSkill()`; progress is persisted in the same storage backend as built-in skills
- `SkillDefinitionRegistry` — thread-safe in-memory registry for custom `SkillDefinition` instances; rejects names that clash with built-in `SkillType` values
- `EzSkillsAPI.getRegisteredSkills()` — returns the list of all currently registered custom skill definitions
- Custom skill XP / level methods on `EzSkillsAPI`: `addExperience`, `getSkillLevel`, `getSkillExperience`, `setSkillLevel` now accept any registered custom skill name in addition to built-in `SkillType` names

### Changed
- Skill GUI (`/skills`) updated to a 36-slot (4-row) layout to accommodate five built-in skills; close button moved to slot 31
- `SkillProfile` stores custom skill progress in a separate `HashMap` alongside the built-in `EnumMap`; `getAllCustom()` exposes the full map for serialisation
- `SkillProfileModel` persists and loads custom skill columns (`<name>_level` / `<name>_experience`) automatically

### Skills

| Skill | Enum | XP base | XP multiplier | Max level |
|-------|------|---------|---------------|-----------|
| Woodcutting | `WOODCUTTING` | 100.0 | 1.5 | 100 |
| Mining | `MINING` | 100.0 | 1.5 | 100 |
| Fishing | `FISHING` | 100.0 | 1.5 | 100 |
| Fighting | `FIGHTING` | 120.0 | 1.6 | 100 |
| Acrobatics | `ACROBATICS` | 80.0 | 1.4 | 100 |

### Abilities

| Ability | Skill | Trigger |
|---------|-------|---------|
| Lumberjack | Woodcutting | Auto-smelt logs on break |
| Spelunker | Mining | Night-vision while underground |
| Angler | Fishing | Reduced fishing wait time |
| Warrior | Fighting | Temporary strength boost on kill streak |
