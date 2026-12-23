package com.github.ezplugins.ezskills.gui;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * Cancels clicks inside the ability overview inventory to prevent item theft, and
 * closes the inventory when the player clicks the barrier (close) button.
 */
public final class AbilityMenuListener implements Listener {

    /**
     * Creates the ability menu listener.
     */
    public AbilityMenuListener() { }

    /**
     * Handles inventory clicks inside the ability overview menu.
     *
     * @param event the click event
     */
    @EventHandler
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof AbilityMenuHolder)) {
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
        if (event.getInventory().getHolder() instanceof AbilityMenuHolder) {
            event.setCancelled(true);
        }
    }
}
