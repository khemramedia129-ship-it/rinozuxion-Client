package com.rinozuxion;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Every option is a list of choices; the first one is the default unless stated. */
public final class Settings {
    public record Option(String key, String title, String def, String[] choices) {}

    static final String[] COLORS = {"White", "Teal", "Gold", "Red", "Green", "Blue", "Pink", "Purple", "Black", "Rainbow"};
    private static final int[] RGB = {0xFFFFFF, 0x2FE0C2, 0xF2C14E, 0xFF5555, 0x55FF55, 0x5599FF, 0xFF77CC, 0xAA66FF, 0x101010};
    private static final String[] YES_NO = {"On", "Off"};
    private static final Map<String, String> SAVED = new TreeMap<>();
    static { load(); }

    private static Option opt(String key, String title, String def, String... choices) {
        return new Option(key, title, def, choices);
    }

    static List<Option> options(String module) {
        List<Option> list = new ArrayList<>();
        switch (module) {
            case "Crosshair" -> {
                list.add(opt("shape", "Shape", "Cross", "Cross", "Dot", "Circle", "T"));
                list.add(opt("color", "Color", "Teal", COLORS));
                list.add(opt("length", "Length", "4", "2", "4", "6", "8"));
                list.add(opt("gap", "Gap", "2", "0", "1", "2", "3", "5"));
                list.add(opt("thickness", "Thickness", "1", "1", "2", "3"));
                list.add(opt("dot", "Center dot", "Off", YES_NO));
                return list;
            }
            case "Zoom" -> {
                list.add(opt("level", "Zoom level", "4x", "2x", "3x", "4x", "6x", "8x"));
                list.add(opt("smooth", "Smooth zoom", "On", YES_NO));
                return list;
            }
            case "Entity Culling" -> {
                list.add(opt("distance", "Hide mobs past", "64", "32", "48", "64", "96", "128"));
                return list;
            }
            case "Particle Reduction" -> {
                list.add(opt("remove", "Remove", "50%", "25%", "50%", "75%", "100%"));
                return list;
            }
            case "FPS Optimizer", "Animation Optimizer", "Fullbright", "Friend Notifications" -> { return list; }
            case "Chat Formatting" -> {
                list.add(opt("time", "Timestamps", "On", YES_NO));
                list.add(opt("friends", "Mark friends", "On", YES_NO));
                return list;
            }
            case "Color Filter" -> {
                list.add(opt("color", "Color", "Gold", COLORS));
                list.add(opt("strength", "Strength", "10%", "5%", "10%", "20%", "30%"));
                return list;
            }
            case "Custom Hotbar", "Damage Indicators" -> {
                list.add(opt("color", "Color", module.equals("Custom Hotbar") ? "Teal" : "Red", COLORS));
                return list;
            }
            case "Hit Particles" -> {
                list.add(opt("type", "Particle", "Crit", "Crit", "Magic", "Hearts", "Flame"));
                return list;
            }
            default -> {}
        }
        list.add(opt("text", "Text color", "White", COLORS));
        list.add(opt("accent", "Accent color", "Teal", COLORS));
        list.add(opt("bg", "Background", "70%", "0%", "25%", "50%", "70%", "100%"));
        list.add(opt("size", "Size", "100%", "75%", "100%", "125%", "150%", "200%"));
        list.add(opt("shadow", "Text shadow", "On", YES_NO));
        switch (module) {
            case "Keystrokes" -> {
                list.add(opt("space", "Space bar", "On", YES_NO));
                list.add(opt("mouse", "Mouse buttons", "Off", YES_NO));
            }
            case "Armor Status" -> {
                list.add(opt("layout", "Layout", "Vertical", "Vertical", "Horizontal"));
                list.add(opt("durability", "Durability", "Number", "Number", "Percent", "Off"));
            }
            default -> {
                list.add(opt("label", "Show label", "On", YES_NO));
                if (module.equals("FPS") || module.equals("Ping"))
                    list.add(opt("smart", "Color by quality", "Off", YES_NO));
                if (module.equals("CPS")) list.add(opt("right", "Right clicks", "Off", YES_NO));
                if (module.equals("Coordinates")) list.add(opt("facing", "Show direction", "Off", YES_NO));
                switch (module) {
                    case "Clock" -> {
                        list.add(opt("format", "Format", "24h", "24h", "12h"));
                        list.add(opt("seconds", "Seconds", "Off", YES_NO));
                    }
                    case "Memory" -> list.add(opt("show", "Show as", "Percent", "Percent", "MB", "Both"));
                    case "Speed" -> {
                        list.add(opt("unit", "Unit", "b/s", "b/s", "km/h"));
                        list.add(opt("decimals", "Decimals", "1", "0", "1", "2"));
                    }
                    case "Direction" -> {
                        list.add(opt("short", "Short name", "Off", YES_NO));
                        list.add(opt("degrees", "Degrees", "Off", YES_NO));
                    }
                    case "Biome" -> list.add(opt("style", "Name style", "Title", "Title", "UPPER", "lower"));
                    case "Day Counter" -> list.add(opt("time", "World time", "Off", YES_NO));
                    case "Session Time" -> list.add(opt("format", "Format", "Clock", "Clock", "Words"));
                    case "Held Item" -> {
                        list.add(opt("total", "Total count", "On", YES_NO));
                        list.add(opt("durability", "Durability", "Off", YES_NO));
                    }
                    case "Combo" -> {
                        list.add(opt("reset", "Resets after", "3s", "2s", "3s", "5s"));
                        list.add(opt("hide", "Hide at zero", "Off", YES_NO));
                    }
                    case "Potion HUD" -> {
                        list.add(opt("time", "Show time", "On", YES_NO));
                        list.add(opt("level", "Level", "Number", "Number", "Roman", "Off"));
                        list.add(opt("warn", "Red when ending", "On", YES_NO));
                    }
                    default -> {}
                }
                if (module.equals("Reach Display")) {
                    list.add(opt("decimals", "Decimals", "2", "1", "2", "3"));
                    list.add(opt("stay", "Stays for", "3s", "3s", "5s", "Always"));
                }
            }
        }
        return list;
    }

    static String get(String module, String key) {
        String saved = SAVED.get(module + "." + key);
        for (Option o : options(module)) {
            if (!o.key().equals(key)) continue;
            return saved != null && List.of(o.choices()).contains(saved) ? saved : o.def();
        }
        return "";
    }

    static boolean is(String module, String key) { return get(module, key).equals("On"); }

    static void cycle(String module, Option o, int step) {
        int i = List.of(o.choices()).indexOf(get(module, o.key()));
        SAVED.put(module + "." + o.key(), o.choices()[Math.floorMod(i + step, o.choices().length)]);
        save();
    }

    static void reset(String module) {
        SAVED.keySet().removeIf(k -> k.startsWith(module + "."));
        save();
    }

    static String value(String key, String def) { return SAVED.getOrDefault(key, def); }

    static void put(String key, String value) {
        SAVED.put(key, value);
        save();
    }

    static boolean vanillaMenu() { return "true".equals(SAVED.get("menu.vanilla")); }

    static void setVanillaMenu(boolean vanilla) {
        SAVED.put("menu.vanilla", "" + vanilla);
        save();
    }

    static int color(String name) {
        for (int i = 0; i < RGB.length; i++) if (COLORS[i].equals(name)) return 0xFF000000 | RGB[i];
        float hue = (System.currentTimeMillis() % 4000) / 4000f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.7f, 1f);
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("rinozuxion-settings.txt"); }

    private static void save() {
        try {
            Files.write(file(), SAVED.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not save options: " + e.getMessage());
        }
    }

    private static void load() {
        if (!Files.exists(file())) return;
        try {
            for (String line : Files.readAllLines(file())) {
                String[] p = line.split("=", 2);
                if (p.length == 2) SAVED.put(p[0], p[1]);
            }
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not load options: " + e.getMessage());
        }
    }
}
