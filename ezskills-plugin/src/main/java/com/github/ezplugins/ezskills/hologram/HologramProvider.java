package com.github.ezplugins.ezskills.hologram;

import java.util.List;
import org.bukkit.Location;

/** Optional display adapter. Calls for a hologram run in its location's region. */
interface HologramProvider {

    Object find(String name) throws ReflectiveOperationException;

    Object create(String name, Location location, List<String> lines) throws ReflectiveOperationException;

    void update(Object hologram, List<String> lines) throws ReflectiveOperationException;

    void remove(String name) throws ReflectiveOperationException;
}
