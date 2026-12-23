package com.github.ezplugins.ezskills.display;

import com.github.ezplugins.ezskills.config.ConfigManager;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Displays recent skill progress on the player's region scheduler. */
public final class ProgressDisplay {

    private final JavaPlugin plugin;

    private final ConfigManager config;

    private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();

    private final Set<UUID> disabled = ConcurrentHashMap.newKeySet();

    public ProgressDisplay(JavaPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    /**
     * Updates the display after an XP award on the player's owning thread.
     *
     * @param id player UUID
     * @param skill skill name
     * @param level current level
     * @param xp current experience
     * @param required next level threshold or zero at maximum
     */
    public void show(UUID id, String skill, int level, double xp, double required) {
        final String mode = mode();
        if (!enabled() || disabled.contains(id) || mode.equals("none")) {
            return;
        }
        final Player player = Bukkit.getPlayer(id);
        if (player == null) {
            return;
        }
        Session session = sessions.get(id);
        if (session != null && !session.mode.equals(mode)) {
            clear(player);
            session = null;
        }
        final boolean first = session == null;
        if (first) {
            session = new Session(mode);
            sessions.put(id, session);
            final Session current = session;
            player.getScheduler().runAtFixedRate(plugin, task -> {
                if (sessions.get(id) != current || !enabled() || disabled.contains(id)
                        || !mode().equals(current.mode) || System.nanoTime() >= current.expires) {
                    if (sessions.get(id) == current) {
                        clear(player);
                    }
                    task.cancel();
                    return;
                }
                render(player, current);
            }, () -> sessions.remove(id, current), 10, 10);
        }
        session.skill = skill;
        session.level = level;
        session.xp = xp;
        session.required = required;
        final int seconds = Math.max(1, Math.min(60, config.getMainConfig()
                .getInt("progress-display.duration-seconds", 4)));
        session.expires = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(seconds);
        if (first) {
            render(player, session);
        }
    }

    /**
     * Toggles this player's session preference.
     *
     * @param player player to toggle
     * @return whether the player opted in
     */
    public boolean toggle(Player player) {
        final UUID id = player.getUniqueId();
        if (disabled.remove(id)) {
            return true;
        }
        disabled.add(id);
        clear(player);
        return false;
    }

    /**
     * Clears a display when a player leaves.
     *
     * @param player departing player
     */
    public void onQuit(Player player) {
        clear(player);
        disabled.remove(player.getUniqueId());
    }

    /** Removes outstanding boss bars during shutdown. */
    public void shutdown() {
        sessions.values().forEach(session -> {
            if (session.bar != null) {
                session.bar.removeAll();
            }
        });
        sessions.clear();
        disabled.clear();
    }

    private boolean enabled() {
        return config.getMainConfig().getBoolean("progress-display.enabled", false);
    }

    private String mode() {
        final String mode = config.getMainConfig().getString("progress-display.mode", "action_bar");
        if (mode == null) {
            return "none";
        }
        final String normalized = mode.toLowerCase(java.util.Locale.ROOT);
        return switch (normalized) {
            case "action_bar", "boss_bar", "xp" -> normalized;
            default -> "none";
        };
    }

    private void render(Player player, Session session) {
        final double fraction = session.required <= 0 ? 1
                : Math.max(0, Math.min(1, session.xp / session.required));
        final String template = config.getMainConfig().getString("progress-display.message",
                "&6{skill} &7Lv. &f{level} &7{xp}/{required} XP");
        final String message = ChatColor.translateAlternateColorCodes('&', template
                .replace("{skill}", session.skill)
                .replace("{level}", Integer.toString(session.level))
                .replace("{xp}", String.format(java.util.Locale.ROOT, "%.1f", session.xp))
                .replace("{required}", String.format(java.util.Locale.ROOT, "%.1f", session.required)));
        switch (session.mode) {
            case "action_bar" -> {
                final Component component = LegacyComponentSerializer.legacySection().deserialize(message);
                player.sendActionBar(component);
            }
            case "boss_bar" -> {
                if (session.bar == null) {
                    session.bar = Bukkit.createBossBar(message, BarColor.GREEN, BarStyle.SOLID);
                    session.bar.addPlayer(player);
                }
                session.bar.setTitle(message);
                session.bar.setProgress(fraction);
            }
            case "xp" -> player.sendExperienceChange((float) fraction, session.level);
            default -> { }
        }
    }

    private void clear(Player player) {
        final Session session = sessions.remove(player.getUniqueId());
        if (session == null) {
            return;
        }
        if (session.bar != null) {
            session.bar.removeAll();
        }
        if (session.mode.equals("xp")) {
            player.sendExperienceChange(player.getExp(), player.getLevel());
        }
    }

    private static final class Session {
        private final String mode;

        private String skill;

        private int level;

        private double xp;

        private double required;

        private long expires;

        private BossBar bar;

        private Session(String mode) {
            this.mode = mode;
        }
    }
}
