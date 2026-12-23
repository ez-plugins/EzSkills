package com.github.ezplugins.ezskills.command;

import com.github.ezplugins.ezskills.api.LeaderboardEntry;
import com.github.ezplugins.ezskills.leaderboard.LeaderboardService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Displays global or skill rankings, including custom skills. */
public final class LeaderboardCommand implements CommandExecutor {

    private final JavaPlugin plugin;

    private final LeaderboardService leaderboards;

    public LeaderboardCommand(JavaPlugin plugin, LeaderboardService leaderboards) {
        this.plugin = plugin;
        this.leaderboards = leaderboards;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        execute(sender, args);
        return true;
    }

    /**
     * Executes the shared command syntax used by /skilltop and /ezskills top.
     *
     * @param sender command sender
     * @param args skill and limit arguments
     */
    public void execute(CommandSender sender, String[] args) {
        final String skill = args.length == 0 || args[0].equalsIgnoreCase("global") ? null : args[0];
        int limit = 10;
        if (args.length > 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /skilltop [global|skill] [limit]");
            return;
        }
        if (args.length == 2) {
            try {
                limit = Integer.parseInt(args[1]);
            }
            catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Limit must be 1-100.");
                return;
            }
        }
        final String title = skill == null ? "Global" : skill.toUpperCase(Locale.ROOT);
        leaderboards.get(skill, limit).whenComplete((entries, error) -> {
            if (error != null) {
                send(sender, () -> sender.sendMessage(ChatColor.RED + "Could not load leaderboard. "
                        + "Check the skill name and limit (1-100)."));
                return;
            }
            Bukkit.getAsyncScheduler().runNow(plugin, task -> {
                final List<String> lines = format(title, entries);
                send(sender, () -> lines.forEach(sender::sendMessage));
            });
        });
    }

    /**
     * Formats a ranking for chat or a hologram. Call off the server thread for offline name lookup.
     *
     * @param title ranking title
     * @param entries ranked entries
     * @return formatted lines
     */
    public static List<String> format(String title, List<LeaderboardEntry> entries) {
        final List<String> lines = new ArrayList<>();
        lines.add("&6=== " + title + " leaderboard ===");
        if (entries.isEmpty()) {
            lines.add("&7No data found.");
        }
        int rank = 1;
        for (LeaderboardEntry entry : entries) {
            final String name = Bukkit.getOfflinePlayer(entry.playerId()).getName();
            lines.add("&7" + rank++ + ". &f" + (name == null ? entry.playerId() : name)
                    + " &7- &6" + entry.score() + " &7(" + String.format(Locale.ROOT, "%.1f", entry.experience())
                    + " XP)");
        }
        return lines.stream().map(line -> ChatColor.translateAlternateColorCodes('&', line)).toList();
    }

    private void send(CommandSender sender, Runnable action) {
        if (sender instanceof Player player) {
            player.getScheduler().run(plugin, task -> action.run(), null);
        }
        else {
            Bukkit.getGlobalRegionScheduler().run(plugin, task -> action.run());
        }
    }
}
