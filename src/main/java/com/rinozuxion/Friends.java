package com.rinozuxion;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;

/** A friend list kept on this computer. "Online" means on the same server as you. */
public final class Friends {
    static final TreeMap<String, String> ALL = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private static Set<String> seen;
    private static int ticks;
    static { load(); }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("rinozuxion-friends.txt"); }

    static String display(String name) {
        String nick = ALL.getOrDefault(name, "");
        return nick.isEmpty() ? name : nick + " (" + name + ")";
    }

    static Set<String> online(MinecraftClient mc) {
        Set<String> names = new HashSet<>();
        if (mc.getNetworkHandler() == null) return names;
        for (var entry : mc.getNetworkHandler().getPlayerList()) {
            String name = entry.getProfile().name();
            if (ALL.containsKey(name)) names.add(name);
        }
        return names;
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.getNetworkHandler() == null) {
            seen = null;
            return;
        }
        // Wait a few seconds after joining so the player list has arrived.
        if (++ticks % 60 != 0) return;
        Set<String> now = online(mc);
        if (seen != null && Modules.on("Friend Notifications")) {
            for (String n : now)
                if (!seen.contains(n)) mc.player.sendMessage(Text.literal("§b[Friends] §f" + display(n) + " is online"), false);
        }
        seen = now;
    }

    static void add(String name, String nick) {
        ALL.remove(name);
        ALL.put(name, nick);
        save();
    }

    static void remove(String name) {
        ALL.remove(name);
        save();
    }

    private static void save() {
        try {
            Files.write(file(), ALL.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not save friends: " + e.getMessage());
        }
    }

    private static void load() {
        if (!Files.exists(file())) return;
        try {
            for (String line : Files.readAllLines(file())) {
                String[] p = line.split("=", 2);
                if (p.length == 2) ALL.put(p[0], p[1]);
            }
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not load friends: " + e.getMessage());
        }
    }
}
