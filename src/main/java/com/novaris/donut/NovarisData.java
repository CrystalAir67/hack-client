package com.novaris.donut;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Properties;

public final class NovarisData {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("novaris-donut-client.properties");
    private static final Properties SETTINGS = new Properties();
    private static final List<String> LOCATIONS = new ArrayList<>();
    private static final Set<String> ENABLED_MODULES = new HashSet<>();
    private static boolean loaded;
    private static boolean miningTrackerEnabled;
    private static long miningMillis;
    private static long lastTick = -1L;

    private NovarisData() {}

    public static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (Files.exists(FILE)) {
                try (InputStream input = Files.newInputStream(FILE)) {
                    SETTINGS.load(input);
                }
            }
            miningTrackerEnabled = Boolean.parseBoolean(SETTINGS.getProperty("miningTracker", "false"));
            miningMillis = Long.parseLong(SETTINGS.getProperty("miningMillis", "0"));
            String modules = SETTINGS.getProperty("enabledModules", "");
            for (String module : modules.split(",")) if (!module.isBlank()) ENABLED_MODULES.add(module);
            int count = Integer.parseInt(SETTINGS.getProperty("locationCount", "0"));
            for (int i = 0; i < Math.min(count, 100); i++) {
                String value = SETTINGS.getProperty("location." + i);
                if (value != null && !value.isBlank()) LOCATIONS.add(value);
            }
        } catch (IOException | NumberFormatException exception) {
            NovarisDonutClient.LOGGER.warn("Could not load Novaris local data", exception);
        }
    }

    public static synchronized void tick(Minecraft client) {
        load();
        long now = System.currentTimeMillis();
        if (miningTrackerEnabled && client.player != null && client.options.keyAttack.isDown()) {
            if (lastTick > 0) miningMillis += Math.min(now - lastTick, 250L);
        }
        lastTick = now;
    }

    public static synchronized void setMiningTrackerEnabled(boolean enabled) {
        load();
        miningTrackerEnabled = enabled;
        lastTick = -1L;
        save();
    }

    public static synchronized boolean isMiningTrackerEnabled() {
        load();
        return miningTrackerEnabled;
    }

    public static synchronized long getMiningMillis() {
        load();
        return miningMillis;
    }

    public static synchronized void resetMiningMillis() {
        load();
        miningMillis = 0L;
        save();
    }


    public static synchronized boolean isModuleEnabled(String name) {
        load();
        return ENABLED_MODULES.contains(name);
    }

    public static synchronized boolean toggleModule(String name) {
        load();
        boolean enabled;
        if (ENABLED_MODULES.contains(name)) {
            ENABLED_MODULES.remove(name);
            enabled = false;
        } else {
            ENABLED_MODULES.add(name);
            enabled = true;
        }
        save();
        return enabled;
    }

    public static synchronized void resetModules() {
        load();
        ENABLED_MODULES.clear();
        save();
    }

    public static synchronized boolean saveCurrentLocation(Minecraft client) {
        load();
        if (client.player == null) return false;
        Vec3 pos = client.player.position();
        String entry = String.format(java.util.Locale.ROOT, "X %.1f, Y %.1f, Z %.1f",
                pos.x, pos.y, pos.z);
        if (LOCATIONS.contains(entry)) return false;
        if (LOCATIONS.size() >= 100) LOCATIONS.remove(0);
        LOCATIONS.add(entry);
        save();
        return true;
    }

    public static synchronized List<String> getLocations() {
        load();
        return List.copyOf(LOCATIONS);
    }

    public static synchronized void removeLastLocation() {
        load();
        if (!LOCATIONS.isEmpty()) {
            LOCATIONS.remove(LOCATIONS.size() - 1);
            save();
        }
    }

    private static void save() {
        SETTINGS.setProperty("miningTracker", Boolean.toString(miningTrackerEnabled));
        SETTINGS.setProperty("miningMillis", Long.toString(miningMillis));
        SETTINGS.setProperty("locationCount", Integer.toString(LOCATIONS.size()));
        SETTINGS.setProperty("enabledModules", String.join(",", ENABLED_MODULES));
        for (int i = 0; i < LOCATIONS.size(); i++) {
            SETTINGS.setProperty("location." + i, LOCATIONS.get(i));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                SETTINGS.store(output, "Novaris Donut Client local settings");
            }
        } catch (IOException exception) {
            NovarisDonutClient.LOGGER.warn("Could not save Novaris local data", exception);
        }
    }
}
