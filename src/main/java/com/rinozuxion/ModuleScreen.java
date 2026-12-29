package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import java.util.List;
import java.util.Map;

public class ModuleScreen extends Screen {
    private static final Map<String, String> INFO = Map.of(
            "FPS", "Frames per second",
            "CPS", "Clicks per second",
            "Ping", "Server delay",
            "Coordinates", "Your position",
            "Reach Display", "Last hit distance",
            "Keystrokes", "WASD and space",
            "Armor Status", "Armor durability",
            "Toggle Sprint", "Sprint when walking");
    private final Screen parent;

    public ModuleScreen(Screen parent) {
        super(Text.literal("Rinozuxion Modules"));
        this.parent = parent;
    }

    private List<String> names() { return List.copyOf(Modules.ALL.keySet()); }
    private int panelW() { return Math.min(360, width - 16); }
    private int panelH() { return 34 + (names().size() + 1) / 2 * 36 + 28; }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return Math.max(2, (height - panelH()) / 2); }
    private int cardW() { return (panelW() - 24) / 2; }
    private int cardX(int i) { return left() + 8 + (i % 2) * (cardW() + 8); }
    private int cardY(int i) { return top() + 34 + (i / 2) * 36; }
    private int doneY() { return top() + panelH() - 24; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int x = left(), y = top(), w = panelW(), h = panelH();
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        g.fill(x, y, x + w, y + h, 0xF0101A20);
        g.fill(x, y, x + w, y + 26, 0xFF0B2A30);
        g.fill(x, y + 26, x + w, y + 28, Hud.ACCENT);
        g.drawTextWithShadow(textRenderer, "RINOZUXION", x + 10, y + 9, Hud.GOLD);
        g.drawTextWithShadow(textRenderer, "MODULES", x + 14 + textRenderer.getWidth("RINOZUXION"), y + 9, Hud.WHITE);
        String count = names().stream().filter(Modules::on).count() + "/" + names().size() + " on";
        g.drawTextWithShadow(textRenderer, count, x + w - 10 - textRenderer.getWidth(count), y + 9, Hud.ACCENT);

        for (int i = 0; i < names().size(); i++) {
            String name = names().get(i);
            boolean on = Modules.on(name);
            int cx = cardX(i), cy = cardY(i), cw = cardW();
            boolean hover = inside(mx, my, cx, cy, cw, 32);
            g.fill(cx, cy, cx + cw, cy + 32, hover ? 0xFF244049 : 0xFF182830);
            g.fill(cx, cy, cx + 3, cy + 32, on ? Hud.ACCENT : 0xFF53636A);
            g.drawTextWithShadow(textRenderer, name, cx + 9, cy + 6, Hud.WHITE);
            g.drawTextWithShadow(textRenderer,
                    textRenderer.trimToWidth(INFO.getOrDefault(name, ""), cw - 56), cx + 9, cy + 19, 0xFF8FA6AD);
            // On/off switch
            int sx = cx + cw - 26, sy = cy + 5;
            g.fill(sx, sy, sx + 20, sy + 10, on ? 0xFF1C8F7C : 0xFF3A454A);
            int knob = sx + 1 + Math.round(10 * Anim.to("switch:" + name, on ? 1 : 0));
            g.fill(knob, sy + 1, knob + 8, sy + 9, Hud.WHITE);
            sy = cy + 19;
            g.drawTextWithShadow(textRenderer, "EDIT", cx + cw - 28, sy + 2,
                    inside(mx, my, cx + cw - 32, cy + 19, 32, 13) ? Hud.GOLD : 0xFF8FA6AD);
            sy = cy + 4;
        }

        footerButton(g, "EDIT HUD", 0, mx, my);
        footerButton(g, Settings.vanillaMenu() ? "MENU: VANILLA" : "MENU: CLIENT", 1, mx, my);
        footerButton(g, "DONE", 2, mx, my);
    }

    private int footerX(int i) { return width / 2 - 140 + i * 95; }

    private void footerButton(DrawContext g, String s, int i, int mx, int my) {
        int x = footerX(i);
        g.fill(x, doneY(), x + 90, doneY() + 18, inside(mx, my, x, doneY(), 90, 18) ? 0xFF2FB39C : 0xFF1C8F7C);
        g.drawTextWithShadow(textRenderer, s, x + 45 - textRenderer.getWidth(s) / 2, doneY() + 5, Hud.WHITE);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        for (int i = 0; i < names().size(); i++) {
            int cx = cardX(i), cy = cardY(i), cw = cardW();
            if (!inside(mx, my, cx, cy, cw, 32)) continue;
            if (click.button() == 1 || inside(mx, my, cx + cw - 32, cy + 19, 32, 13))
                client.setScreen(new ModuleSettings(this, names().get(i)));
            else Modules.toggle(names().get(i));
            return true;
        }
        if (inside(mx, my, footerX(0), doneY(), 90, 18)) {
            if (client.player != null) client.setScreen(new HudEditor(this));
            return true;
        }
        if (inside(mx, my, footerX(1), doneY(), 90, 18)) {
            Settings.setVanillaMenu(!Settings.vanillaMenu());
            // Outside a world, show the chosen menu right away.
            if (client.player == null) client.setScreen(new TitleScreen());
            return true;
        }
        if (inside(mx, my, footerX(2), doneY(), 90, 18)) {
            close();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
