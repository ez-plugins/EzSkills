---
layout: default
title: Abilities
parent: Server Owners
nav_order: 5
---

# Abilities

EzSkills includes `TREE_FELLER` for Woodcutting. Other plugins can register abilities for built-in or custom skills. Effects are handled by integrations listening to ability events.

## Loadouts

Use `/loadout abilities` to see unlocked abilities, then save a combination with `/loadout save <name> <ability>...` and equip it with `/loadout select <name>`.

With no selection, all unlocked abilities are available. Selecting a loadout limits preparation and activation to its abilities. Switching ends excluded active abilities. Use `/loadout clear` to remove the selection while keeping saved combinations.

## Timing

Built-in ability timing is configured in `abilities.yml`. Custom abilities provide timing through their definitions. See [Commands](commands) for administration and [Configuration](configuration) for loadout limits.
