# EzSkills — Skill progression for Minecraft

![Version](https://img.shields.io/badge/Latest%20version-2.1.0-blue)
![Minecraft](https://img.shields.io/badge/Minecraft-26.4.1-blue)
![Software](https://img.shields.io/badge/Server%20software-Paper%20%7C%20Folia-blue)
![Java](https://img.shields.io/badge/Requires-Java%2025+-brightgreen)

EzSkills provides shared skill levels, XP, timed abilities and leaderboards for your server. Integrate plugins such as [EzTree](https://www.spigotmc.org/resources/117223/) and [EzMine](https://modrinth.com/plugin/ezmine) through the API.

## Features

- Five built-in skills: Woodcutting, Mining, Fishing, Fighting and Acrobatics.
- Register custom skills and abilities from other plugins.
- Save and switch ability loadouts using unlocked abilities.
- Global and per-skill leaderboards, including offline players.
- Optional action bar, boss bar or XP progress display.
- Optional native TextDisplay or DecentHolograms leaderboards.
- Configurable XP curves, ability timing and per-plugin XP multipliers.
- YAML and MySQL storage.

## Player commands

| Command | Description |
|---------|-------------|
| `/skills` | View skill progress |
| `/abilities` | View ability states |
| `/loadout list` | View saved combinations |
| `/loadout abilities` | List unlocked abilities |
| `/loadout save <name> <ability>...` | Save or replace a combination |
| `/loadout select <name>` | Equip a saved combination |
| `/loadout delete <name>` | Delete a combination |
| `/loadout clear` | Remove the selection |
| `/skilltop [global\|skill] [limit]` | View rankings |
| `/skills hud` | Toggle the progress display for this session |

Player commands require `ezskills.use`, granted by default.

## Administration

`/ezskills` requires `ezskills.admin` (operators by default). Use `get`, `info`, `addxp`, `setlevel`, `reset`, `resetall`, `top`, `ability` and `reload` for management.

- `/ezskills hologram refresh` requests an immediate refresh.
- `/ezskills hologram remove <id>` removes a configured hologram.

## Configuration

Configure loadout limits, progress display mode, holograms and plugin XP overrides in `config.yml`. Holograms refresh every 30 seconds by default. Change `hologram-update-interval-seconds` to adjust the interval. Use `skills.yml` for XP curves, `abilities.yml` for built-in ability timings and `storage.yml` for storage.

## Developer API

Register abilities with `EzSkillsAPI.registerAbility(plugin, definition)`. Define the associated skill and minimum level using `AbilityDefinition`. Listen for ability activation and deactivation events to apply and remove effects. The API also supports skill registration, XP awards, leaderboard queries and asynchronous loadout management.

See the [documentation](https://ez-plugins.github.io/EzSkills/) for integration examples.

## Requirements

Java 25 and Paper 26.4.1 or a compatible fork. Folia support is declared; use a compatible Folia build and compatible versions of optional integrations. Spigot alone is unsupported.

## Support

[Documentation](https://ez-plugins.github.io/EzSkills/) · [Discord](https://discord.gg/yWP95XfmBS) · [Issues](https://github.com/ez-plugins/EzSkills/issues)
