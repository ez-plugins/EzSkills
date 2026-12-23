---
layout: default
title: Events
parent: Developer Docs
nav_order: 3
---

# Events

Events are in `com.github.ezplugins.ezskills.api.event`.

- `SkillLevelUpEvent` reports a built-in skill level increase.
- `EzSkillsAbilityPrepareEvent` reports preparation.
- `EzSkillsAbilityActivateEvent` reports activation.
- `EzSkillsAbilityDeactivateEvent` reports expiry or cancellation, including when a loadout switch removes an active ability.

Use `getAbilityName()` to identify abilities in event handlers. Custom abilities can have a null `getAbilityType()`.

```java
@EventHandler
public void onActivate(EzSkillsAbilityActivateEvent event) {
    if (!"EZMINE_ORE_VISION".equals(event.getAbilityName())) return;
    // Apply the effect to event.getPlayer().
}
```

Player events run on the player's owning thread. Schedule other world or entity operations using the appropriate Folia scheduler.
