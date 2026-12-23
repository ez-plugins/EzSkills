package com.github.ezplugins.ezskills.hologram;

import java.lang.reflect.Method;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;

/** Reflection keeps DecentHolograms optional at runtime. */
final class DecentHologramsProvider implements HologramProvider {

    private final Method find;

    private final Method create;

    private final Method update;

    private final Method remove;

    DecentHologramsProvider(Plugin plugin) throws ReflectiveOperationException {
        final Class<?> api = Class.forName("eu.decentsoftware.holograms.api.DHAPI",
                true, plugin.getClass().getClassLoader());
        find = api.getMethod("getHologram", String.class);
        create = api.getMethod("createHologram", String.class, Location.class, List.class);
        update = api.getMethod("setHologramLines", find.getReturnType(), List.class);
        remove = api.getMethod("removeHologram", String.class);
    }

    @Override
    public Object find(String name) throws ReflectiveOperationException {
        return find.invoke(null, name);
    }

    @Override
    public Object create(String name, Location location, List<String> lines) throws ReflectiveOperationException {
        return create.invoke(null, name, location, lines);
    }

    @Override
    public void update(Object hologram, List<String> lines) throws ReflectiveOperationException {
        update.invoke(null, hologram, lines);
    }

    @Override
    public void remove(String name) throws ReflectiveOperationException {
        remove.invoke(null, name);
    }
}
