---
layout: default
title: MySQL
parent: Storage
---

# MySQL

Configure the database in `storage.yml` and set `storage.type` to `mysql`. Create the database before starting EzSkills.

EzSkills creates its player table and adds missing columns automatically, including `custom_skills` and `ability_loadouts`. Back up existing data and grant the database account ALTER permission for upgrades. Loadouts and selections are stored alongside skill progress.
