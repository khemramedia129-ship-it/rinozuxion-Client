package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Favorite servers, or your screenshots. */
public class ListScreen extends Screen {
    private final Screen parent;
    private final boolean servers;
    private TextFieldWidget address;
    private int page;
    private String note = "";

    public ListScreen(Screen parent, boolean servers) {
        super(Text.literal(servers ? "Favorite servers" : "Screenshots"));
        this.parent = parent;
        this.servers = servers;
    }

    private int rows() { return Math.max(1, (height - 100) / 18); }
    private File folder() { return new File(client.runDirectory, "screenshots"); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        if (servers) {
            address = new TextFieldWidget(textRenderer, width / 2 - 140, 30, 200, 18, Text.literal("Address"));
            address.setPlaceholder(Text.literal("play.example.net"));
            address.setMaxLength(100);
            addDrawableChild(address);
            button("Add", width / 2 + 68, 29, 72, () -> {
                String a = address.getText().trim();
                if (a.isEmpty() || a.contains(" ")) return;
                Servers.add(a);
                address.setText("");
            });
            Servers.ALL.forEach(Servers::check);
        } else {
            button("Open folder", width / 2 - 140, 29, 100, () -> Util.getOperatingSystem().open(folder()));
        }
        button("Next page", width / 2 - 104, height - 28, 100, () -> page++);
        button("Back", width / 2 + 4, height - 28, 100, this::close);
    }

    private List<String> all() {
        if (servers) return Servers.ALL;
        File[] files = folder().listFiles((dir, n) -> n.endsWith(".png"));
        if (files == null) return List.of();
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        return Arrays.stream(files).map(File::getName).toList();
    }

    private List<String> shown() {
        List<String> all = all();
        if (page * rows() >= all.size()) page = 0;
        return new ArrayList<>(all.subList(page * rows(), Math.min(all.size(), (page + 1) * rows())));
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawTextWithShadow(textRenderer, title, width / 2 - 140, 14, Hud.ACCENT);
        g.drawTextWithShadow(textRenderer, note, width / 2 - 20, 14, Hud.GOLD);
        List<String> list = shown();
        for (int i = 0; i < list.size(); i++) {
            int y = 56 + i * 18;
            g.fill(width / 2 - 140, y, width / 2 + 140, y + 16, Hud.PANEL);
            g.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(list.get(i), 140), width / 2 - 136, y + 4, Hud.WHITE);
            if (servers) {
                g.drawTextWithShadow(textRenderer, Servers.STATUS.getOrDefault(list.get(i), ""), width / 2 + 8, y + 4, Hud.WHITE);
                g.drawTextWithShadow(textRenderer, "JOIN", width / 2 + 100, y + 4, Hud.ACCENT);
                g.drawTextWithShadow(textRenderer, "X", width / 2 + 130, y + 4, 0xFFFF5555);
            } else {
                g.drawTextWithShadow(textRenderer, "COPY PATH", width / 2 + 40, y + 4, Hud.GOLD);
                g.drawTextWithShadow(textRenderer, "OPEN", width / 2 + 112, y + 4, Hud.ACCENT);
            }
        }
        if (list.isEmpty()) g.drawTextWithShadow(textRenderer, servers ? "No favorite servers yet." : "No screenshots yet. Press F2 in a world.", width / 2 - 140, 60, 0xFFAAAAAA);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        List<String> list = shown();
        double x = click.x() - width / 2.0;
        for (int i = 0; i < list.size(); i++) {
            int y = 56 + i * 18;
            if (click.y() < y || click.y() >= y + 16) continue;
            String item = list.get(i);
            if (servers) {
                if (x >= 96 && x < 124) {
                    // Leave the current world first from the pause menu.
                    if (client.world != null) note = "Disconnect first";
                    else ConnectScreen.connect(this, client, ServerAddress.parse(item),
                            new ServerInfo(item, item, ServerInfo.ServerType.OTHER), false, null);
                    return true;
                }
                if (x >= 124 && x < 140) {
                    Servers.remove(item);
                    return true;
                }
            } else {
                if (x >= 36 && x < 104) {
                    client.keyboard.setClipboard(new File(folder(), item).getAbsolutePath());
                    note = "Path copied";
                    return true;
                }
                if (x >= 108 && x < 140) {
                    Util.getOperatingSystem().open(new File(folder(), item));
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
