package com.rinozuxion;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import javax.naming.directory.InitialDirContext;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Favorite servers and a small status check (the same request the server list makes). */
public final class Servers {
    static final List<String> ALL = new ArrayList<>();
    static final Map<String, String> STATUS = new ConcurrentHashMap<>();
    static { load(); }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("rinozuxion-servers.txt"); }

    static void add(String address) {
        if (!ALL.contains(address)) ALL.add(address);
        save();
        check(address);
    }

    static void remove(String address) {
        ALL.remove(address);
        save();
    }

    static void check(String address) {
        STATUS.put(address, "§7checking...");
        CompletableFuture.runAsync(() -> STATUS.put(address, ping(address)));
    }

    private static String ping(String address) {
        String[] parts = address.split(":", 2);
        String host = parts[0];
        int port = 25565;
        try {
            if (parts.length == 2) port = Integer.parseInt(parts[1]);
            else {
                // Many servers point to another host and port with an SRV record.
                try {
                    var record = new InitialDirContext().getAttributes("dns:/_minecraft._tcp." + host, new String[]{"SRV"}).get("srv");
                    if (record != null) {
                        String[] srv = record.get().toString().split(" ");
                        port = Integer.parseInt(srv[2]);
                        host = srv[3].replaceAll("\\.$", "");
                    }
                } catch (javax.naming.NamingException noRecord) {
                    // No SRV record: use the address as typed.
                }
            }
            try (Socket socket = new Socket()) {
                socket.setSoTimeout(4000);
                long start = System.currentTimeMillis();
                socket.connect(new InetSocketAddress(host, port), 4000);
                var out = new DataOutputStream(socket.getOutputStream());
                var bytes = new ByteArrayOutputStream();
                var hand = new DataOutputStream(bytes);
                hand.writeByte(0);
                writeVarInt(hand, -1);
                byte[] name = host.getBytes(StandardCharsets.UTF_8);
                writeVarInt(hand, name.length);
                hand.write(name);
                hand.writeShort(port);
                writeVarInt(hand, 1);
                writeVarInt(out, bytes.size());
                out.write(bytes.toByteArray());
                out.write(new byte[]{1, 0});
                out.flush();

                var in = new DataInputStream(socket.getInputStream());
                readVarInt(in);
                long ms = System.currentTimeMillis() - start;
                readVarInt(in);
                int length = readVarInt(in);
                if (length <= 0 || length > 1_000_000) return "§cbad reply";
                byte[] json = new byte[length];
                in.readFully(json);
                var players = JsonParser.parseString(new String(json, StandardCharsets.UTF_8))
                        .getAsJsonObject().getAsJsonObject("players");
                return "§a" + players.get("online").getAsInt() + "/" + players.get("max").getAsInt() + " §7" + ms + " ms";
            }
        } catch (IOException | RuntimeException e) {
            return "§coffline";
        }
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            byte b = in.readByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return value;
        }
        throw new IOException("VarInt too long");
    }

    private static void save() {
        try {
            Files.write(file(), ALL);
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not save servers: " + e.getMessage());
        }
    }

    private static void load() {
        if (!Files.exists(file())) return;
        try {
            ALL.addAll(Files.readAllLines(file()));
        } catch (IOException e) {
            System.err.println("Rinozuxion: could not load servers: " + e.getMessage());
        }
    }
}
