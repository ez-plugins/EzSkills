package com.github.ezplugins.ezskills.hologram;

import com.github.ezplugins.ezskills.command.LeaderboardCommand;
import com.github.ezplugins.ezskills.config.ConfigManager;
import com.github.ezplugins.ezskills.leaderboard.LeaderboardService;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/** Refreshes configured leaderboard holograms when DecentHolograms is installed. */
public final class LeaderboardHolograms implements Listener {

    private final JavaPlugin plugin;

    private final ConfigManager config;

    private final LeaderboardService leaderboards;

    private final Map<String, Owned> owned = new ConcurrentHashMap<>();

    private HologramProvider provider;

    private ScheduledTask timer;

    private long timerIntervalTicks;

    private volatile boolean active;

    private final java.util.concurrent.atomic.AtomicBoolean chunkRefreshPending =
            new java.util.concurrent.atomic.AtomicBoolean();

    private final java.util.concurrent.atomic.AtomicLong revision = new java.util.concurrent.atomic.AtomicLong();

    public LeaderboardHolograms(JavaPlugin plugin, ConfigManager config, LeaderboardService leaderboards) {
        this.plugin = plugin;
        this.config = config;
        this.leaderboards = leaderboards;
    }

    /** Starts the optional integration if the provider is available. */
    public void start() {
        final String selection = config.getMainConfig().getString("hologram-provider", "auto");
        final Plugin decent = Bukkit.getPluginManager().getPlugin("DecentHolograms");
        if (!"native".equalsIgnoreCase(selection) && decent != null && decent.isEnabled()) {
            try {
                provider = new DecentHologramsProvider(decent);
            }
            catch (ReflectiveOperationException | LinkageError e) {
                plugin.getLogger().warning("Unsupported DecentHolograms API: " + e);
            }
        }
        if (provider == null) {
            provider = new TextDisplayProvider();
            plugin.getLogger().info("Using native TextDisplay holograms.");
        }
        active = true;
        Bukkit.getPluginManager().registerEvents(this, plugin);
        configureTimer(true);
    }

    /** Removes holograms created by this integration. */
    public synchronized void stop() {
        active = false;
        if (timer != null) {
            timer.cancel();
        }
        owned.forEach(this::remove);
        owned.clear();
    }

    /**
     * Requests an immediate refresh of configured holograms.
     *
     * @return whether the integration is active
     */
    public boolean refreshNow() {
        if (!active) {
            return false;
        }
        Bukkit.getGlobalRegionScheduler().execute(plugin, this::refresh);
        return true;
    }

    /**
     * Removes a configured hologram and saves the configuration.
     * Call from the global scheduler.
     *
     * @param id configuration key
     * @return whether the key or a managed hologram existed
     */
    public boolean removeConfigured(String id) {
        if (!id.matches("[a-zA-Z0-9_-]+")) {
            return false;
        }
        final String path = "leaderboard-holograms." + id;
        final boolean exists = config.getMainConfig().contains(path) || owned.containsKey("ezskills_" + id);
        if (!exists) {
            return false;
        }
        config.getMainConfig().set(path, null);
        plugin.saveConfig();
        refresh();
        return true;
    }

    /**
     * Recreates a hologram when its chunk becomes available.
     *
     * @param event loaded chunk event
     */
    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        final ConfigurationSection section = config.getMainConfig().getConfigurationSection("leaderboard-holograms");
        if (!active || section == null) {
            return;
        }
        for (String id : section.getKeys(false)) {
            final String path = id + ".";
            if (event.getWorld().getName().equals(section.getString(path + "world"))
                    && ((int) Math.floor(section.getDouble(path + "x")) >> 4) == event.getChunk().getX()
                    && ((int) Math.floor(section.getDouble(path + "z")) >> 4) == event.getChunk().getZ()
                    && chunkRefreshPending.compareAndSet(false, true)) {
                Bukkit.getGlobalRegionScheduler().run(plugin, task -> {
                    chunkRefreshPending.set(false);
                    refresh();
                });
                return;
            }
        }
    }

    private synchronized void configureTimer(boolean initial) {
        if (!active) {
            return;
        }
        final int seconds = config.getMainConfig().getInt("hologram-update-interval-seconds", 30);
        final long ticks = updateIntervalTicks(seconds);
        if (timer != null && timerIntervalTicks == ticks) {
            return;
        }
        if (timer != null) {
            timer.cancel();
        }
        timerIntervalTicks = ticks;
        timer = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> refresh(),
                initial ? 20L : ticks, ticks);
    }

    static long updateIntervalTicks(int seconds) {
        return Math.max(1L, seconds) * 20L;
    }

    private void refresh() {
        if (!active) {
            return;
        }
        configureTimer(false);
        final long currentRevision = revision.incrementAndGet();
        leaderboards.invalidate();
        final Map<String, Location> desired = new HashMap<>();
        final ConfigurationSection section = config.getMainConfig().getConfigurationSection("leaderboard-holograms");
        if (section != null) {
            for (String id : section.getKeys(false)) {
                if (!id.matches("[a-zA-Z0-9_-]+")) {
                    continue;
                }
                final String path = id + ".";
                final var world = Bukkit.getWorld(section.getString(path + "world", ""));
                if (world == null) {
                    continue;
                }
                final String name = "ezskills_" + id;
                final Location location = new Location(world, section.getDouble(path + "x"),
                        section.getDouble(path + "y"), section.getDouble(path + "z"));
                desired.put(name, location);
                final String skill = section.getString(path + "skill", "global");
                final String selected = skill.equalsIgnoreCase("global") ? null : skill;
                final int limit = Math.max(1, Math.min(20, section.getInt(path + "limit", 10)));
                leaderboards.get(selected, limit).whenComplete((entries, error) -> {
                    if (error != null || !active) {
                        if (error != null) {
                            plugin.getLogger().warning("Could not load hologram ranking " + id + ": "
                                    + error.getMessage());
                        }
                        return;
                    }
                    Bukkit.getAsyncScheduler().runNow(plugin, task -> {
                        final List<String> lines = LeaderboardCommand.format(
                                selected == null ? "Global" : selected, entries);
                        if (active) {
                            Bukkit.getRegionScheduler().execute(plugin, location,
                                    () -> update(name, location, lines, currentRevision));
                        }
                    });
                });
            }
        }
        owned.forEach((name, current) -> {
            if (!current.location.equals(desired.get(name))) {
                Bukkit.getRegionScheduler().execute(plugin, current.location, () -> {
                    removeOwned(name, current, currentRevision);
                });
            }
        });
    }

    private synchronized void update(String name, Location location, List<String> lines, long currentRevision) {
        if (!active || revision.get() != currentRevision
                || !location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
            return;
        }
        try {
            final Owned current = owned.get(name);
            if (current != null) {
                if (provider.find(name) == current.hologram) {
                    if (current.location.equals(location)) {
                        provider.update(current.hologram, lines);
                    }
                    return;
                }
                owned.remove(name, current);
            }
            if (provider.find(name) != null) {
                plugin.getLogger().warning("Hologram name already in use: " + name);
                return;
            }
            final Object hologram = provider.create(name, location, lines);
            owned.put(name, new Owned(location, hologram));
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            plugin.getLogger().warning("Could not update hologram " + name + ": " + e);
        }
    }

    private synchronized void removeOwned(String name, Owned current, long currentRevision) {
        if (active && revision.get() == currentRevision && owned.get(name) == current && remove(name, current)) {
            owned.remove(name, current);
        }
    }

    private boolean remove(String name, Owned current) {
        try {
            if (provider.find(name) == current.hologram) {
                provider.remove(name);
            }
            return true;
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            plugin.getLogger().warning("Could not remove hologram " + name + ": " + e);
            return false;
        }
    }

    private record Owned(Location location, Object hologram) {
    }
}
