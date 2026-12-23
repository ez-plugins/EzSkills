package com.github.ezplugins.ezskills.hologram;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;

/** Native holograms. All entity operations run in the hologram's region. */
final class TextDisplayProvider implements HologramProvider {

    private final Map<String, TextDisplay> displays = new ConcurrentHashMap<>();

    @Override
    public Object find(String name) {
        final TextDisplay display = displays.get(name);
        if (display != null && !display.isValid()) {
            displays.remove(name, display);
            return null;
        }
        return display;
    }

    @Override
    public Object create(String name, Location location, List<String> lines) {
        final TextDisplay display = location.getWorld().spawn(location, TextDisplay.class, entity -> {
            entity.setPersistent(false);
            entity.setBillboard(Display.Billboard.CENTER);
            entity.text(component(lines));
            entity.addScoreboardTag(name);
        });
        displays.put(name, display);
        return display;
    }

    @Override
    public void update(Object hologram, List<String> lines) {
        ((TextDisplay) hologram).text(component(lines));
    }

    @Override
    public void remove(String name) {
        final TextDisplay display = displays.get(name);
        if (display != null) {
            display.remove();
            displays.remove(name, display);
        }
    }

    private static Component component(List<String> lines) {
        return LegacyComponentSerializer.legacySection().deserialize(String.join("\n", lines));
    }
}
