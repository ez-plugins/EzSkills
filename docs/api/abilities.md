---
layout: default
title: Abilities API
parent: Developer Docs
nav_order: 5
---

# Abilities API

Register abilities in your plugin's `onEnable` after EzSkills loads. Add `depend: [EzSkills]` or `softdepend: [EzSkills]` to your plugin descriptor. Guard calls when using a soft dependency.

```java
import com.github.ezplugins.ezskills.ability.AbilityDefinition;
import com.github.ezplugins.ezskills.api.EzSkillsAPI;

EzSkillsAPI.registerAbility(this, new AbilityDefinition() {
    public String getName() { return "EZMINE_ORE_VISION"; }
    public String getDisplayName() { return "Ore Vision"; }
    public String getDescription() { return "Reveal nearby ore."; }
    public String getSkillName() { return "MINING"; }
    public int getRequiredSkillLevel() { return 10; }
});
```

Use a globally unique identifier. `getSkillName()` accepts a built-in or registered custom skill, or null for no skill requirement. The required level defaults to 1. Override `getIcon()`, `getPreparationWindowSeconds()`, `getActiveDurationSeconds()` and `getCooldownSeconds()` as needed.

Implement effects with `EzSkillsAbilityActivateEvent` and clean up with `EzSkillsAbilityDeactivateEvent`. Use `event.getAbilityName()` for built-in and custom abilities. `getAbilityType()` can be null for custom abilities.

## Lifecycle and loadouts

```java
boolean unlocked = EzSkillsAPI.isAbilityUnlocked(playerId, "EZMINE_ORE_VISION");
boolean equipped = EzSkillsAPI.isAbilityEquipped(playerId, "EZMINE_ORE_VISION");
EzSkillsAPI.prepareAbility(playerId, "EZMINE_ORE_VISION");
EzSkillsAPI.activateAbility(playerId, "EZMINE_ORE_VISION");
EzSkillsAPI.deactivateAbility(playerId, "EZMINE_ORE_VISION");
```

Preparation and activation respect the selected loadout. Without a selection, all unlocked abilities are available.

```java
EzSkillsAPI.saveAbilityLoadout(playerId, "mining", List.of("EZMINE_ORE_VISION"))
    .thenCompose(saved -> saved
        ? EzSkillsAPI.selectAbilityLoadout(playerId, "mining")
        : CompletableFuture.completedFuture(false));
```

Save, select, delete and clear return `CompletableFuture<Boolean>`. They require an online player with a loaded profile. Use `getAbilityLoadouts`, `getSelectedAbilityLoadout`, `deleteAbilityLoadout` and `clearAbilityLoadout` to manage selections. `getRegisteredAbilities` lists definitions and `getAbilitySource` returns the supplied plugin name when available.

Schedule world and player operations on the appropriate Folia scheduler when handling asynchronous results.
