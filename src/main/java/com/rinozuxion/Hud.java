package com.rinozuxion;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.ArrayDeque;

public final class Hud {
    static final int PANEL = 0xB0081A1F, ACCENT = 0xFF2FE0C2, GOLD = 0xFFF2C14E, WHITE = 0xFFFFFFFF;
    static final String[] ELEMENTS = {"FPS", "CPS", "Ping", "Coordinates", "Reach Display", "Keystrokes", "Armor Status", "Toggle Sprint",
            "Clock", "Memory", "Speed", "Direction", "Biome", "Day Counter", "Session Time", "Held Item", "Combo", "Potion HUD",
            "Potion Status", "Chunk Display", "Memory Monitor", "Performance Graph"};
    private static final int[] samples = new int[60];
    private static long sampled;
    static double speed;
    static int combo;
    private static final long START = System.currentTimeMillis();
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static void render(DrawContext g, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
        if (l && !leftDown) left.add(now);
        if (r && !rightDown) right.add(now);
        leftDown = l;
        rightDown = r;
        while (!left.isEmpty() && now - left.peekFirst() > 1000) left.removeFirst();
        while (!right.isEmpty() && now - right.peekFirst() > 1000) right.removeFirst();

        if (now - sampled > 100) {
            sampled = now;
            System.arraycopy(samples, 1, samples, 0, samples.length - 1);
            samples[samples.length - 1] = mc.getCurrentFps();
        }
        if (mc.currentScreen instanceof HudEditor) return;
        for (String name : ELEMENTS) {
            float a = Anim.to("hud:" + name, Modules.on(name) && live(mc, name) ? 1 : 0);
            if (a < 0.03f) continue;
            int[] size = size(mc, name);
            int[] p = HudLayout.position(name, g.getScaledWindowWidth(), g.getScaledWindowHeight(), size[0], size[1]);
            // Grow and fade from the middle while turning on or off.
            float grow = 0.6f + 0.4f * a;
            paint(g, mc, name, p[0] + size[0] * (1 - grow) / 2, p[1] + size[1] * (1 - grow) / 2, grow, a, false);
        }
    }

    private static boolean live(MinecraftClient mc, String name) {
        if (name.equals("Reach Display")) {
            String stay = Settings.get(name, "stay");
            if (stay.equals("Always")) return true;
            return System.currentTimeMillis() - Rinozuxion.lastHit < (stay.equals("5s") ? 5000 : 3000);
        }
        if (name.equals("Combo") && Settings.is(name, "hide")) return combo > 0;
        if (name.equals("Ping")) return ping(mc) >= 0;
        return true;
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return -1;
        var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? -1 : entry.getLatency();
    }

    private static String label(String name) {
        if (!Settings.is(name, "label")) return "";
        return switch (name) {
            case "Coordinates" -> "XYZ";
            case "Reach Display" -> "REACH";
            case "Ping" -> "PING";
            case "Toggle Sprint" -> "SPRINT";
            case "Memory" -> "RAM";
            case "Direction" -> "FACING";
            case "Day Counter" -> "DAY";
            case "Session Time" -> "PLAYED";
            case "Held Item" -> "HELD";
            case "Chunk Display" -> "CHUNKS";
            default -> name;
        };
    }

    private static String value(MinecraftClient mc, String name) {
        return switch (name) {
            case "FPS" -> "" + mc.getCurrentFps();
            case "CPS" -> Settings.is(name, "right") ? left.size() + " | " + right.size() : "" + left.size();
            case "Ping" -> Math.max(0, ping(mc)) + " ms";
            case "Coordinates" -> String.format("%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
                    + (Settings.is(name, "facing") ? " " + mc.player.getHorizontalFacing().name() : "");
            case "Toggle Sprint" -> mc.player.isSprinting() ? "RUNNING" : "READY";
            case "Clock" -> {
                String pattern = Settings.get(name, "format").equals("12h") ? "h:mm" : "HH:mm";
                if (Settings.is(name, "seconds")) pattern += ":ss";
                if (Settings.get(name, "format").equals("12h")) pattern += " a";
                yield java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern(pattern, java.util.Locale.US));
            }
            case "Memory" -> {
                Runtime rt = Runtime.getRuntime();
                long used = rt.totalMemory() - rt.freeMemory();
                String percent = used * 100 / rt.maxMemory() + "%", mb = used / 1048576 + " MB";
                String show = Settings.get(name, "show");
                yield show.equals("MB") ? mb : show.equals("Both") ? mb + " (" + percent + ")" : percent;
            }
            case "Speed" -> {
                String unit = Settings.get(name, "unit");
                yield String.format("%." + Settings.get(name, "decimals") + "f ", unit.equals("km/h") ? speed * 3.6 : speed) + unit;
            }
            case "Direction" -> {
                String dir = mc.player.getHorizontalFacing().name();
                if (Settings.is(name, "short")) dir = dir.substring(0, 1);
                if (Settings.is(name, "degrees"))
                    dir += " " + Math.floorMod(Math.round(mc.player.getYaw()), 360);
                yield dir;
            }
            case "Biome" -> {
                String biome = mc.world.getBiome(mc.player.getBlockPos()).getKey()
                        .map(k -> k.getValue().getPath().replace('_', ' ')).orElse("unknown");
                yield switch (Settings.get(name, "style")) {
                    case "UPPER" -> biome.toUpperCase();
                    case "lower" -> biome;
                    default -> java.util.Arrays.stream(biome.split(" "))
                            .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
                            .collect(java.util.stream.Collectors.joining(" "));
                };
            }
            case "Day Counter" -> {
                long time = mc.world.getTimeOfDay();
                String day = "" + time / 24000;
                // Tick 0 is 6 in the morning.
                if (Settings.is(name, "time"))
                    day += String.format("  %02d:%02d", (time / 1000 + 6) % 24, time % 1000 * 60 / 1000);
                yield day;
            }
            case "Session Time" -> {
                long s = (System.currentTimeMillis() - START) / 1000;
                yield Settings.get(name, "format").equals("Words")
                        ? s / 3600 + "h " + s / 60 % 60 + "m"
                        : String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
            }
            case "Held Item" -> {
                ItemStack held = mc.player.getMainHandStack();
                if (held.isEmpty()) yield "-";
                String out = held.getName().getString();
                if (Settings.is(name, "total")) out += " x" + mc.player.getInventory().count(held.getItem());
                if (Settings.is(name, "durability") && held.isDamageable())
                    out += " [" + (held.getMaxDamage() - held.getDamage()) + "]";
                yield out;
            }
            case "Combo" -> "" + combo;
            case "Chunk Display" -> mc.world.getChunkManager().getLoadedChunkCount() + " loaded, "
                    + mc.worldRenderer.getCompletedChunkCount() + " drawn";
            default -> String.format("%." + Settings.get(name, "decimals") + "f", Rinozuxion.lastReach);
        };
    }

    private static float scale(String name) {
        return Integer.parseInt(Settings.get(name, "size").replace("%", "")) / 100f;
    }

    private static int[] baseSize(MinecraftClient mc, String name) {
        if (name.equals("Keystrokes")) {
            int h = 42;
            if (Settings.is(name, "mouse")) h += 22;
            if (Settings.is(name, "space")) h += 22;
            return new int[]{64, h};
        }
        if (name.equals("Armor Status"))
            return Settings.get(name, "layout").equals("Horizontal") ? new int[]{194, 18} : new int[]{48, 78};
        if (name.equals("Potion Status")) return new int[]{Math.max(1, mc.player.getStatusEffects().size()) * 26 + 4, 34};
        if (name.equals("Memory Monitor")) return new int[]{110, 24};
        if (name.equals("Performance Graph")) return new int[]{124, 46};
        if (name.equals("Potion HUD")) {
            var lines = potions(mc);
            int w = 80;
            for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s) + 12);
            return new int[]{w, lines.size() * 12 + 4};
        }
        String label = label(name);
        int lw = label.isEmpty() ? 0 : mc.textRenderer.getWidth(label) + 6;
        return new int[]{lw + mc.textRenderer.getWidth(value(mc, name)) + 12, 14};
    }

    static int[] size(MinecraftClient mc, String name) {
        int[] s = baseSize(mc, name);
        float k = scale(name);
        return new int[]{Math.round(s[0] * k), Math.round(s[1] * k)};
    }

    static void draw(DrawContext g, MinecraftClient mc, String name, int x, int y, boolean preview) {
        paint(g, mc, name, x, y, 1, 1, preview);
    }

    private static int fade(int color, float a) {
        return (Math.round((color >>> 24) * a) << 24) | (color & 0xFFFFFF);
    }

    private record Style(int text, int accent, int bg, boolean shadow) {}

    private static void paint(DrawContext g, MinecraftClient mc, String name, float x, float y, float grow, float a, boolean preview) {
        int bgAlpha = Integer.parseInt(Settings.get(name, "bg").replace("%", "")) * 255 / 100;
        Style st = new Style(fade(Settings.color(Settings.get(name, "text")), a),
                fade(Settings.color(Settings.get(name, "accent")), a),
                fade((bgAlpha << 24) | 0x081A1F, a), Settings.is(name, "shadow"));
        float k = scale(name) * grow;
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(x, y);
        g.getMatrices().scale(k, k);
        if (name.equals("Keystrokes")) keys(g, mc, name, st);
        else if (name.equals("Armor Status")) armor(g, mc, name, st, preview);
        else if (name.equals("Potion HUD")) {
            var lines = potions(mc);
            int[] s = baseSize(mc, name);
            g.fill(0, 0, s[0], s[1], st.bg());
            g.fill(0, 0, 2, s[1], st.accent());
            for (int i = 0; i < lines.size(); i++) text(g, mc, lines.get(i), 6, 4 + i * 12, st.text(), st.shadow());
        }
        else if (name.equals("Potion Status")) status(g, mc, name, st);
        else if (name.equals("Memory Monitor")) memory(g, mc, st);
        else if (name.equals("Performance Graph")) graph(g, mc, st);
        else chip(g, mc, name, st, a);
        g.getMatrices().popMatrix();
    }

    private static void status(DrawContext g, MinecraftClient mc, String name, Style st) {
        int[] size = baseSize(mc, name);
        g.fill(0, 0, size[0], size[1], st.bg());
        int x = 4;
        for (var e : mc.player.getStatusEffects()) {
            g.drawGuiTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.client.gui.hud.InGameHud.getEffectTexture(e.getEffectType()), x + 2, 2, 18, 18);
            int s = e.getDuration() / 20;
            String time = e.isInfinite() ? "--" : s / 60 + ":" + String.format("%02d", s % 60);
            text(g, mc, time, x + 11 - mc.textRenderer.getWidth(time) / 2, 23, st.text(), st.shadow());
            x += 26;
        }
    }

    private static void memory(DrawContext g, MinecraftClient mc, Style st) {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / 1048576, max = rt.maxMemory() / 1048576;
        g.fill(0, 0, 110, 24, st.bg());
        text(g, mc, used + " / " + max + " MB", 5, 3, st.text(), st.shadow());
        g.fill(5, 15, 105, 20, 0x80404850);
        g.fill(5, 15, 5 + (int) (100 * used / max), 20, st.accent());
    }

    private static void graph(DrawContext g, MinecraftClient mc, Style st) {
        int top = 1;
        for (int v : samples) top = Math.max(top, v);
        g.fill(0, 0, 124, 46, st.bg());
        text(g, mc, "FPS " + mc.getCurrentFps() + "  max " + top, 2, 3, st.text(), st.shadow());
        for (int i = 0; i < samples.length; i++) {
            int h = samples[i] * 30 / top;
            g.fill(2 + i * 2, 44 - h, 3 + i * 2, 44, st.accent());
        }
    }

    private static java.util.List<String> potions(MinecraftClient mc) {
        var lines = new java.util.ArrayList<String>();
        for (var e : mc.player.getStatusEffects()) {
            int s = e.getDuration() / 20, level = e.getAmplifier() + 1;
            String line = e.getEffectType().value().getName().getString();
            String mode = Settings.get("Potion HUD", "level");
            String[] roman = {"I", "II", "III", "IV", "V"};
            if (mode.equals("Number")) line += " " + level;
            if (mode.equals("Roman")) line += " " + (level >= 1 && level <= 5 ? roman[level - 1] : level);
            if (Settings.is("Potion HUD", "time"))
                line += "  " + (e.isInfinite() ? "--" : String.format("%d:%02d", s / 60, s % 60));
            if (Settings.is("Potion HUD", "warn") && !e.isInfinite() && s < 10) line = "§c" + line;
            lines.add(line);
        }
        if (lines.isEmpty()) lines.add("No effects");
        return lines;
    }

    private static void text(DrawContext g, MinecraftClient mc, String s, int x, int y, int color, boolean shadow) {
        g.drawText(mc.textRenderer, s, x, y, color, shadow);
    }

    private static void chip(DrawContext g, MinecraftClient mc, String name, Style st, float a) {
        int w = baseSize(mc, name)[0];
        g.fill(0, 0, w, 14, st.bg());
        g.fill(0, 0, 2, 14, st.accent());
        String label = label(name);
        int x = 6;
        if (!label.isEmpty()) {
            text(g, mc, label, x, 3, st.accent(), st.shadow());
            x += mc.textRenderer.getWidth(label) + 6;
        }
        int color = st.text();
        if (Settings.is(name, "smart")) {
            int v = name.equals("FPS") ? mc.getCurrentFps() : ping(mc);
            boolean good = name.equals("FPS") ? v >= 60 : v <= 80;
            boolean okay = name.equals("FPS") ? v >= 30 : v <= 180;
            color = fade(good ? 0xFF55FF55 : okay ? 0xFFFFD24D : 0xFFFF5555, a);
        }
        text(g, mc, value(mc, name), x, 3, color, st.shadow());
    }

    private static void keys(DrawContext g, MinecraftClient mc, String name, Style st) {
        var o = mc.options;
        key(g, mc, o.forwardKey, "W", 22, 0, 20, st);
        key(g, mc, o.leftKey, "A", 0, 22, 20, st);
        key(g, mc, o.backKey, "S", 22, 22, 20, st);
        key(g, mc, o.rightKey, "D", 44, 22, 20, st);
        int y = 44;
        if (Settings.is(name, "mouse")) {
            key(g, mc, o.attackKey, "LMB", 0, y, 31, st);
            key(g, mc, o.useKey, "RMB", 33, y, 31, st);
            y += 22;
        }
        if (Settings.is(name, "space")) key(g, mc, o.jumpKey, "SPACE", 0, y, 64, st);
    }

    private static void key(DrawContext g, MinecraftClient mc, KeyBinding k, String s, int x, int y, int w, Style st) {
        g.fill(x, y, x + w, y + 20, k.isPressed() ? st.accent() : st.bg());
        text(g, mc, s, x + (w - mc.textRenderer.getWidth(s)) / 2, y + 6, st.text(), st.shadow());
    }

    private static void armor(DrawContext g, MinecraftClient mc, String name, Style st, boolean preview) {
        boolean flat = Settings.get(name, "layout").equals("Horizontal");
        String mode = Settings.get(name, "durability");
        int n = 0;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack s = mc.player.getEquippedStack(slot);
            if (s.isEmpty() && !preview) continue;
            int x = flat ? n * 49 : 0, y = flat ? 0 : n * 20;
            g.fill(x, y, x + 47, y + 18, st.bg());
            g.fill(x, y, x + 1, y + 18, st.accent());
            g.drawItem(s, x + 3, y + 1);
            if (s.isDamageable() && !mode.equals("Off")) {
                int hp = s.getMaxDamage() - s.getDamage();
                String v = mode.equals("Percent") ? hp * 100 / s.getMaxDamage() + "%" : "" + hp;
                text(g, mc, v, x + 21, y + 5, st.text(), st.shadow());
            }
            n++;
        }
    }
}
