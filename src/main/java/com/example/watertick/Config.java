package com.example.watertick;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final int MAX_DELAY = 5;

    public static boolean enabled = true;
    /** Ticks between placing the water and picking it back up. 0 = same tick. */
    public static int delay = 1;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("watertick.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (InputStream in = Files.newInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            delay = Math.max(0, Math.min(MAX_DELAY, Integer.parseInt(p.getProperty("delay", "1"))));
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("delay", Integer.toString(delay));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "WaterTick settings");
        } catch (IOException ignored) {
        }
    }
}
