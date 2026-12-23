package com.github.ezplugins.ezskills.command;

import com.github.ezplugins.ezskills.ability.AbilityDefinitionRegistry;
import com.github.ezplugins.ezskills.ability.LoadoutManager;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Manages a player's saved ability combinations. */
public final class LoadoutCommand implements CommandExecutor, TabCompleter {

    private static final List<String> ACTIONS = List.of("list", "abilities", "save", "select", "delete", "clear");

    private final JavaPlugin plugin;

    private final LoadoutManager loadouts;

    private final AbilityDefinitionRegistry definitions;

    public LoadoutCommand(JavaPlugin plugin, LoadoutManager loadouts, AbilityDefinitionRegistry definitions) {
        this.plugin = plugin;
        this.loadouts = loadouts;
        this.definitions = definitions;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command is for players only.");
            return true;
        }
        final var id = player.getUniqueId();
        final String action = args.length == 0 ? "list" : args[0].toLowerCase(Locale.ROOT);
        switch (action) {
            case "list" -> {
                player.sendMessage(ChatColor.GOLD + "Ability loadouts");
                player.sendMessage(ChatColor.GRAY + "Selected: " + loadouts.selected(id));
                loadouts.get(id).entrySet().stream().sorted(java.util.Map.Entry.comparingByKey())
                        .forEach(entry -> player.sendMessage(ChatColor.YELLOW + entry.getKey()
                                + ChatColor.GRAY + " - " + String.join(", ", entry.getValue())));
            }
            case "abilities" -> {
                player.sendMessage(ChatColor.GOLD + "Unlocked abilities");
                definitions.getNames().stream().filter(name -> loadouts.unlocked(id, name)).sorted()
                        .forEach(name -> player.sendMessage(ChatColor.YELLOW + name));
            }
            case "save" -> {
                if (args.length < 3) {
                    usage(player);
                }
                else {
                    finish(player, loadouts.save(id, args[1], Arrays.asList(args).subList(2, args.length)), "Saved.");
                }
            }
            case "select" -> {
                if (args.length == 2) {
                    finish(player, loadouts.select(id, args[1]), "Selected.");
                }
                else {
                    usage(player);
                }
            }
            case "delete" -> {
                if (args.length == 2) {
                    finish(player, loadouts.delete(id, args[1]), "Deleted.");
                }
                else {
                    usage(player);
                }
            }
            case "clear" -> finish(player, loadouts.clear(id), "Selection cleared.");
            default -> usage(player);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player)) {
            return List.of();
        }
        final List<String> options;
        if (args.length == 1) {
            options = ACTIONS;
        }
        else if (args.length == 2 && (args[0].equalsIgnoreCase("select") || args[0].equalsIgnoreCase("delete"))) {
            options = List.copyOf(loadouts.get(player.getUniqueId()).keySet());
        }
        else if (args.length >= 3 && args[0].equalsIgnoreCase("save")) {
            options = definitions.getNames().stream()
                    .filter(name -> loadouts.unlocked(player.getUniqueId(), name)).toList();
        }
        else {
            return List.of();
        }
        final String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix)).toList();
    }

    private void finish(Player player, CompletableFuture<Boolean> result, String success) {
        result.whenComplete((ok, error) -> player.getScheduler().run(plugin, task -> {
            if (error != null) {
                plugin.getLogger().warning("Loadout operation failed: " + error);
            }
            player.sendMessage(Boolean.TRUE.equals(ok) && error == null
                    ? ChatColor.GREEN + success
                    : ChatColor.RED + "Could not change loadout. Check names, unlocks and limits.");
        }, null));
    }

    private static void usage(Player player) {
        player.sendMessage(ChatColor.YELLOW + "/loadout <list|abilities|save <name> <ability>...|select <name>"
                + "|delete <name>|clear>");
    }
}
