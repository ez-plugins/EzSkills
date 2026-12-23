package com.github.ezplugins.ezskills.gui;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * Cancels clicks inside the skills menu to prevent item removal.
 */
public final class SkillMenuListener implements Listener {

    /**
     * Creates the skill menu listener.
     */
    public SkillMenuListener() { }

    @EventHandler
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof SkillMenuHolder)) {
            return;
        }
        event.setCancelled(true);
        if (event.getCurrentItem() != null
                && event.getCurrentItem().getType() == Material.BARRIER) {
            final var player = event.getWhoClicked();
            final var inventory = event.getInventory();
            player.getScheduler().run(JavaPlugin.getProvidingPlugin(getClass()), task -> {
                if (player.getOpenInventory().getTopInventory().equals(inventory)) {
                    player.closeInventory();
                }
            }, null);
        }
    }

    @EventHandler
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof SkillMenuHolder) {
            event.setCancelled(true);
        }
    }
}
