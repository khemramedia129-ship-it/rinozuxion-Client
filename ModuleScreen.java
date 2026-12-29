package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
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
                    textRenderer.trimToWidth(INFO.getOrDefault(name, ""), cw - 38), cx + 9, cy + 19, 0xFF8FA6AD);
            // On/off switch
            int sx = cx + cw - 26, sy = cy + 11;
            g.fill(sx, sy, sx + 20, sy + 10, on ? 0xFF1C8F7C : 0xFF3A454A);
            int knob = on ? sx + 11 : sx + 1;
            g.fill(knob, sy + 1, knob + 8, sy + 9, Hud.WHITE);
        }

        int dx = width / 2 - 50;
        g.fill(dx, doneY(), dx + 100, doneY() + 18, inside(mx, my, dx, doneY(), 100, 18) ? 0xFF2FB39C : 0xFF1C8F7C);
        g.drawTextWithShadow(textRenderer, "DONE", width / 2 - textRenderer.getWidth("DONE") / 2, doneY() + 5, Hud.WHITE);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        for (int i = 0; i < names().size(); i++) {
            if (inside(mx, my, cardX(i), cardY(i), cardW(), 32)) {
                Modules.toggle(names().get(i));
                return true;
            }
        }
        if (inside(mx, my, width / 2 - 50, doneY(), 100, 18)) {
            close();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
