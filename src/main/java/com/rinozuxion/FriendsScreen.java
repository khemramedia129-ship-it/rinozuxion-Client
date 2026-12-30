package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;

public class FriendsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget name, nick;
    private int page;

    public FriendsScreen(Screen parent) {
        super(Text.literal("Friends"));
        this.parent = parent;
    }

    private int rows() { return Math.max(1, (height - 100) / 18); }

    @Override
    protected void init() {
        tabs();
        name = new TextFieldWidget(textRenderer, width / 2 - 140, 30, 100, 18, Text.literal("Name"));
        name.setPlaceholder(Text.literal("Player name"));
        name.setMaxLength(16);
        nick = new TextFieldWidget(textRenderer, width / 2 - 36, 30, 100, 18, Text.literal("Nickname"));
        nick.setPlaceholder(Text.literal("Nickname"));
        addDrawableChild(name);
        addDrawableChild(nick);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add / Save"), b -> {
            String n = name.getText().trim();
            if (!n.matches("[A-Za-z0-9_]{1,16}")) return;
            Friends.add(n, nick.getText().trim());
            name.setText("");
            nick.setText("");
        }).dimensions(width / 2 + 68, 29, 72, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Next page"), b -> page++)
                .dimensions(width / 2 - 104, height - 28, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(width / 2 + 4, height - 28, 100, 20).build());
    }

    private void tabs() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Servers"), b -> client.setScreen(new ListScreen(this, true)))
                .dimensions(width / 2 - 20, 6, 70, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Screenshots"), b -> client.setScreen(new ListScreen(this, false)))
                .dimensions(width / 2 + 56, 6, 84, 20).build());
    }

    private java.util.List<String> shown() {
        var all = new ArrayList<>(Friends.ALL.keySet());
        if (page * rows() >= all.size()) page = 0;
        return all.subList(page * rows(), Math.min(all.size(), (page + 1) * rows()));
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawTextWithShadow(textRenderer, "FRIENDS (" + Friends.ALL.size() + ")", width / 2 - 140, 14, Hud.ACCENT);
        var online = Friends.online(client);
        var list = shown();
        for (int i = 0; i < list.size(); i++) {
            int y = 56 + i * 18;
            String n = list.get(i);
            g.fill(width / 2 - 140, y, width / 2 + 140, y + 16, Hud.PANEL);
            g.drawTextWithShadow(textRenderer, "●", width / 2 - 134, y + 4, online.contains(n) ? 0xFF55FF55 : 0xFF777777);
            g.drawTextWithShadow(textRenderer, Friends.display(n), width / 2 - 122, y + 4, Hud.WHITE);
            g.drawTextWithShadow(textRenderer, "X", width / 2 + 128, y + 4, 0xFFFF5555);
        }
        if (list.isEmpty()) g.drawTextWithShadow(textRenderer, "No friends added yet.", width / 2 - 140, 60, 0xFFAAAAAA);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        var list = shown();
        for (int i = 0; i < list.size(); i++) {
            int y = 56 + i * 18;
            if (click.y() < y || click.y() >= y + 16) continue;
            if (click.x() >= width / 2 + 122 && click.x() < width / 2 + 140) {
                Friends.remove(list.get(i));
                return true;
            }
            if (click.x() >= width / 2 - 140 && click.x() < width / 2 + 122) {
                // Click a friend to edit their nickname.
                name.setText(list.get(i));
                nick.setText(Friends.ALL.get(list.get(i)));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
