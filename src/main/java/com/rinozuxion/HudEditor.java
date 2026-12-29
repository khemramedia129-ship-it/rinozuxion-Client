package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private final Screen parent;
    private String dragging;
    private double grabX, grabY;

    public HudEditor(Screen parent) {
        super(Text.literal("Edit HUD"));
        this.parent = parent;
    }

    // Keep the world sharp so you can see where things will be.
    @Override
    public void renderBackground(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x50000000);
    }

    private int[] bounds(String name) {
        int[] s = Hud.size(client, name);
        int[] p = HudLayout.position(name, width, height, s[0], s[1]);
        return new int[]{p[0], p[1], s[0], s[1]};
    }

    private boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(DrawContext g, String text, int x, int mx, int my) {
        int y = height - 56;
        g.fill(x, y, x + 70, y + 18, over(mx, my, x, y, 70, 18) ? 0xFF2FB39C : 0xFF1C8F7C);
        g.drawTextWithShadow(textRenderer, text, x + 35 - textRenderer.getWidth(text) / 2, y + 5, Hud.WHITE);
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        for (String name : Hud.ELEMENTS) {
            if (!Modules.on(name)) continue;
            int[] b = bounds(name);
            Hud.draw(g, client, name, b[0], b[1], true);
            int c = name.equals(dragging) || over(mx, my, b[0], b[1], b[2], b[3]) ? Hud.GOLD : 0x80FFFFFF;
            g.fill(b[0], b[1], b[0] + b[2], b[1] + 1, c);
            g.fill(b[0], b[1] + b[3] - 1, b[0] + b[2], b[1] + b[3], c);
            g.fill(b[0], b[1], b[0] + 1, b[1] + b[3], c);
            g.fill(b[0] + b[2] - 1, b[1], b[0] + b[2], b[1] + b[3], c);
        }
        String help = "Drag the boxes to move them";
        g.drawTextWithShadow(textRenderer, help, width / 2 - textRenderer.getWidth(help) / 2, height - 70, Hud.WHITE);
        button(g, "RESET", width / 2 - 74, mx, my);
        button(g, "DONE", width / 2 + 4, mx, my);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        double mx = click.x(), my = click.y();
        for (int i = Hud.ELEMENTS.length - 1; i >= 0; i--) {
            String name = Hud.ELEMENTS[i];
            if (!Modules.on(name)) continue;
            int[] b = bounds(name);
            if (over(mx, my, b[0], b[1], b[2], b[3])) {
                dragging = name;
                grabX = mx - b[0];
                grabY = my - b[1];
                return true;
            }
        }
        if (over(mx, my, width / 2 - 74, height - 56, 70, 18)) {
            HudLayout.reset();
            HudLayout.save();
            return true;
        }
        if (over(mx, my, width / 2 + 4, height - 56, 70, 18)) {
            close();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return false;
        int[] s = Hud.size(client, dragging);
        HudLayout.set(dragging, (int) (click.x() - grabX), (int) (click.y() - grabY), width, height, s[0], s[1]);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging == null) return false;
        dragging = null;
        HudLayout.save();
        return true;
    }

    @Override
    public void close() {
        HudLayout.save();
        client.setScreen(parent);
    }
}
