package com.rinozuxion;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ModuleScreen extends Screen {
    private final Screen parent;

    public ModuleScreen(Screen parent) {
        super(Text.literal("Rinozuxion Modules"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int i = 0;
        for (String name : Modules.ALL.keySet()) {
            addDrawableChild(ButtonWidget.builder(label(name), b -> {
                Modules.toggle(name);
                b.setMessage(label(name));
            }).dimensions(width / 2 - 154 + (i % 2) * 158, 40 + (i / 2) * 24, 150, 20).build());
            i++;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 75, 44 + ((i + 1) / 2) * 24, 150, 20).build());
    }

    private static Text label(String name) {
        return Text.literal(name + ": " + (Modules.on(name) ? "§aON" : "§cOFF"));
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawTextWithShadow(textRenderer, title, (width - textRenderer.getWidth(title)) / 2, 20, Hud.ACCENT);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
