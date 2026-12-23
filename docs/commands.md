---
layout: default
title: Commands
parent: Server Owners
nav_order: 6
---

# Commands

## Players

These commands require `ezskills.use`, granted by default.

| Command | Description |
|---------|-------------|
| `/skills` | Open skill progress |
| `/skills hud` | Toggle progress display for this session |
| `/abilities` | View ability states |
| `/loadout list` | List saved combinations and selection |
| `/loadout abilities` | List unlocked abilities |
| `/loadout save <name> <ability>...` | Save or replace a combination |
| `/loadout select <name>` | Equip a saved combination |
| `/loadout delete <name>` | Delete a combination |
| `/loadout clear` | Clear the selection |
| `/skilltop [global\|skill] [limit]` | View rankings, with a limit from 1 to 100 |

## Administrators

All `/ezskills` commands require `ezskills.admin`.

| Command | Description |
|---------|-------------|
| `/ezskills get <player> <skill>` | Inspect a skill |
| `/ezskills info <player>` | Inspect a profile |
| `/ezskills addxp <player> <skill> <amount>` | Award XP |
| `/ezskills setlevel <player> <skill> <level>` | Set a level |
| `/ezskills reset <player> <skill>` | Reset one skill |
| `/ezskills resetall <player>` | Reset all skills |
| `/ezskills top [global\|skill] [limit]` | View rankings |
| `/ezskills ability <player> <ability>` | Activate an ability |
| `/ezskills hologram refresh` | Request a refresh |
| `/ezskills hologram remove <id>` | Remove a configured hologram |
| `/ezskills reload` | Reload configuration |

Skill and ability identifiers are case-insensitive.
