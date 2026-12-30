package com.rinozuxion;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Modules {
    public static final Map<String, Boolean> ALL = new LinkedHashMap<>();
    static {
        for (String n : new String[]{"FPS", "CPS", "Ping", "Coordinates", "Reach Display", "Keystrokes", "Armor Status"})
            ALL.put(n, true);
        ALL.put("Toggle Sprint", false);
        for (String n : new String[]{"Clock", "Memory", "Speed", "Direction", "Biome", "Day Counter",
                "Session Time", "Held Item", "Combo", "Potion HUD"})
            ALL.put(n, false);
        for (String n : new String[]{"Fullbright", "Color Filter", "Custom Hotbar", "Damage Indicators",
                "Hit Particles", "Friend Notifications", "Chat Formatting"})
            ALL.put(n, false);
        for (String n : new String[]{"Potion Status", "Crosshair", "Zoom", "FPS Optimizer", "Entity Culling", "Particle Reduction",
                "Animation Optimizer", "Chunk Display", "Memory Monitor", "Performance Graph"})
            ALL.put(n, false);
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("rinozuxion.txt"); }

    public static boolean on(String name) { return ALL.getOrDefault(name, false); }

    public static void toggle(String name) {
        ALL.put(name, !on(name));
        try {
            Files.write(file(), ALL.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not save settings: " + e.getMessage());
        }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            for (String line : Files.readAllLines(file())) {
                String[] p = line.split("=", 2);
                if (p.length == 2 && ALL.containsKey(p[0])) ALL.put(p[0], Boolean.parseBoolean(p[1]));
            }
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not load settings: " + e.getMessage());
        }
    }
}
