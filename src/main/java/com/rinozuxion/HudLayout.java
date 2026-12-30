package com.rinozuxion;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Saved HUD positions, as fractions of the free space so they survive window resizing. */
public final class HudLayout {
    private static final Map<String, double[]> SAVED = new HashMap<>();
    static { load(); }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("rinozuxion-hud.txt"); }

    static int[] position(String name, int screenW, int screenH, int w, int h) {
        int freeW = Math.max(0, screenW - w), freeH = Math.max(0, screenH - h);
        double[] f = SAVED.get(name);
        if (f != null) return new int[]{(int) Math.round(f[0] * freeW), (int) Math.round(f[1] * freeH)};
        int[] d = switch (name) {
            case "FPS" -> new int[]{6, 6};
            case "CPS" -> new int[]{6, 22};
            case "Ping" -> new int[]{6, 38};
            case "Coordinates" -> new int[]{6, 54};
            case "Reach Display" -> new int[]{6, 70};
            case "Keystrokes" -> new int[]{6, 90};
            case "Toggle Sprint" -> new int[]{6, screenH - 20};
            case "Clock", "Memory", "Speed", "Direction", "Biome", "Day Counter", "Session Time", "Held Item", "Combo", "Potion HUD" ->
                    new int[]{screenW - 110, 6 + 16 * java.util.List.of("Clock", "Memory", "Speed", "Direction", "Biome",
                            "Day Counter", "Session Time", "Held Item", "Combo", "Potion HUD").indexOf(name)};
            case "Potion Status" -> new int[]{screenW / 2 - 40, 6};
            case "Chunk Display" -> new int[]{120, 6};
            case "Memory Monitor" -> new int[]{120, 24};
            case "Performance Graph" -> new int[]{120, 52};
            default -> new int[]{screenW - 48, screenH / 2 - 40};
        };
        return new int[]{Math.min(d[0], freeW), Math.min(d[1], freeH)};
    }

    static void set(String name, int x, int y, int screenW, int screenH, int w, int h) {
        int freeW = Math.max(1, screenW - w), freeH = Math.max(1, screenH - h);
        SAVED.put(name, new double[]{Math.clamp((double) x / freeW, 0, 1), Math.clamp((double) y / freeH, 0, 1)});
    }

    static void reset() { SAVED.clear(); }

    static void save() {
        List<String> lines = new ArrayList<>();
        SAVED.forEach((name, f) -> lines.add(name + "=" + f[0] + "," + f[1]));
        try {
            Files.write(file(), lines);
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not save HUD layout: " + e.getMessage());
        }
    }

    private static void load() {
        if (!Files.exists(file())) return;
        try {
            for (String line : Files.readAllLines(file())) {
                String[] p = line.split("[=,]");
                if (p.length == 3) SAVED.put(p[0], new double[]{Double.parseDouble(p[1]), Double.parseDouble(p[2])});
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Rinozuxion: could not load HUD layout: " + e.getMessage());
        }
    }
}
