# EzSkills

A lightweight, extensible skill progression system for Minecraft servers running Paper or Folia.

[![JitPack](https://jitpack.io/v/ez-plugins/EzSkills.svg)](https://jitpack.io/#ez-plugins/EzSkills)
[![GitHub release](https://img.shields.io/github/release/ez-plugins/EzSkills.svg)](https://github.com/ez-plugins/EzSkills/releases)
[![Modrinth](https://img.shields.io/modrinth/v/AwpXN7HO?label=Modrinth)](https://modrinth.com/plugin/AwpXN7HO)
[![Codecov](https://img.shields.io/codecov/c/github/ez-plugins/EzSkills)](https://codecov.io/gh/ez-plugins/EzSkills)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE.md)

## Features

- Five built-in skills: **Woodcutting**, **Mining**, **Fishing**, **Fighting**, and **Acrobatics**
- **Custom skills API** — register your own skills at runtime via `SkillDefinition` and `EzSkillsAPI.registerSkill()`
- Asynchronous, non-blocking storage backed by [Jaloquent](https://github.com/EzFramework/Jaloquent)
- YAML flat-file storage out of the box; MySQL with a config switch
- Clean public API module (`ezskills-api`) for other plugins to integrate

## Leaderboards and progress displays

- `/skilltop global [limit]` shows total skill levels.
- `/skilltop <skill> [limit]` shows a built-in or registered custom skill.
- `/ezskills top` supports the same arguments for administrators.
- Enable `progress-display` in `config.yml` to show recent XP awards through
  `action_bar`, `boss_bar`, or `xp`. Players can opt out for their session
  with `/skills hud`. XP mode temporarily changes the client display and restores
  the player's current vanilla XP display when it expires.

MySQL upgrades add a nullable `custom_skills` column automatically. The database account needs ALTER permission for the first upgrade. Back up your data before upgrading.

Rankings include offline players in YAML and MySQL. Global scores sum levels
across registered skills. Current XP breaks ties, followed by UUID. Rankings
refresh on demand every 30 seconds. Limits range from 1 to 100.

### Optional holograms

Configure entries under `leaderboard-holograms` in
`config.yml`. The world must be loaded. For example

```yaml
leaderboard-holograms:
  spawn:
    world: world
    x: 0.5
    y: 80
    z: 0.5
    skill: global
    limit: 10
```

The `auto` provider uses DecentHolograms when available and falls back to native
TextDisplay entities. Set `hologram-provider: native` to always use TextDisplays.

Set `hologram-update-interval-seconds` in `config.yml` to control the refresh rate
(default 30, minimum 1). `/ezskills reload` applies changes immediately.
Use `/ezskills hologram refresh` to refresh immediately
or `/ezskills hologram remove spawn` to remove the `spawn` entry and its managed hologram.
Removing an entry from the config and running `/ezskills reload` also removes it. Use a provider version compatible with
your server software and Folia if applicable. Existing holograms with the same
name are left untouched. EzSkills creates names with the `ezskills_` prefix.

### Leaderboard API

```java
// Null selects the global ranking. Handle completion asynchronously.
EzSkillsAPI.getLeaderboard("MINING", 10).thenAccept(entries -> {
    // Each entry contains playerId(), score() and experience().
});
```

Results are immutable. Invalid skill names or limits produce a failed future.
Schedule Bukkit player or world operations on the appropriate Folia scheduler
when handling results.

## Ability loadouts

Players can save and switch combinations with `/loadout`.

- `/loadout abilities` lists unlocked abilities.
- `/loadout save mining MINE_SPEED ORE_VISION` saves or replaces a combination.
- `/loadout select mining` equips it.
- `/loadout list`, `/loadout delete mining`, and `/loadout clear` manage selections.

With no selection, all unlocked abilities remain available for existing integrations.
Selecting a combination restricts API preparation and activation to its abilities.
Switching deactivates excluded abilities. Clearing a selection restores access to
all unlocked abilities. Combinations and selections are saved with the player profile.

Configure `ability-loadouts.max-loadouts` and `ability-loadouts.max-abilities`
in `config.yml`. Defaults are 5 and 3. Limits are capped at 50 and 10.

### Register abilities from another plugin

```java
EzSkillsAPI.registerAbility(this, new AbilityDefinition() {
    public String getName() { return "EZMINE_ORE_VISION"; }
    public String getDisplayName() { return "Ore Vision"; }
    public String getDescription() { return "Reveal nearby ore."; }
    public String getSkillName() { return "MINING"; }
    public int getRequiredSkillLevel() { return 10; }
});
```

Register during the integration's `onEnable`, after EzSkills. Use unique
identifiers across plugins. Listen for EzSkills ability events to implement the
ability's effects. `isAbilityUnlocked` checks the skill requirement and
`isAbilityEquipped` also checks the selection. The API provides
`saveAbilityLoadout`, `selectAbilityLoadout`, `deleteAbilityLoadout`, and
`clearAbilityLoadout` as futures. Changes require an online player with a loaded
profile. MySQL upgrades add an `ability_loadouts` column and require ALTER
permission for the first upgrade.

## Requirements

- Java 25
- Paper 26.4.1 or a compatible Paper fork
- Folia 26.3 or a compatible Folia fork

The plugin uses Paper's entity schedulers for player operations. Folia 26.4.1
support depends on a matching server build being available. Spigot alone is
unsupported.

## Installation

For upgrades to 2.1.0, back up your data first. MySQL may need ALTER permission to add the `custom_skills` and `ability_loadouts` columns. See the [changelog](CHANGELOG.md) for release notes.

Download the latest release from the [Releases page](https://github.com/ez-plugins/EzSkills/releases)
and drop the jar into your server's `plugins/` folder.

## API

### Maven - GitHub Packages

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/ez-plugins/EzSkills</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.ez-plugins.EzSkills</groupId>
    <artifactId>ezskills-api</artifactId>
    <version>2.1.0</version>
</dependency>
```

### Maven - JitPack

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.ez-plugins.EzSkills</groupId>
    <artifactId>ezskills-api</artifactId>
    <version>2.1.0</version>
</dependency>
```

### Quick start

```java
import com.github.ezplugins.ezskills.api.EzSkillsAPI;

// Get a player's woodcutting level
int level = EzSkillsAPI.getSkillLevel(player, "WOODCUTTING");

// Add experience
EzSkillsAPI.addExperience(player.getUniqueId(), "MINING", 25.0);
```

Player mutations initiated through the API are scheduled on the player's
region when called from another thread. They may complete after the call
returns. Profile getters expose live data, so integrations should avoid
mutating profiles directly.

See the [docs](docs/README.md) for full documentation.

## Storage

| Backend | Description |
|---------|-------------|
| `yaml`  | Default. Stores everything in `plugins/EzSkills/players.yml`. |
| `mysql` | High-performance MySQL/MariaDB backend. Configure in `storage.yml`. |

## Contributing

Pull requests are welcome. Please run `mvn verify` before submitting.

## License

[MIT](LICENSE.md)
