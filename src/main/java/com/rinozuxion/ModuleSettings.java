package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class ModuleSettings extends Screen {
    private final Screen parent;
    private final String module;

    public ModuleSettings(Screen parent, String module) {
        super(Text.literal(module + " options"));
        this.parent = parent;
        this.module = module;
    }

    private final long opened = System.currentTimeMillis();

    private int left() { return width / 2 - 110; }
    private int top() { return Math.max(2, (height - (26 + Settings.options(module).size() * 18 + 26)) / 2); }
    private int rowY(int i) { return top() + 26 + i * 18; }
    private int footer() { return rowY(Settings.options(module).size()) + 4; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(DrawContext g, String s, int x, int mx, int my) {
        g.fill(x, footer(), x + 106, footer() + 18, inside(mx, my, x, footer(), 106, 18) ? 0xFF2FB39C : 0xFF1C8F7C);
        g.drawTextWithShadow(textRenderer, s, x + 53 - textRenderer.getWidth(s) / 2, footer() + 5, Hud.WHITE);
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int x = left(), y = top();
        // Pop open: grow from the centre with a slight overshoot.
        float t = Math.min(1, (System.currentTimeMillis() - opened) / 220f) - 1;
        float pop = 0.7f + 0.3f * (1 + 2.7f * t * t * t + 1.7f * t * t);
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(width / 2f * (1 - pop), height / 2f * (1 - pop));
        g.getMatrices().scale(pop, pop);
        g.fill(x - 6, y, x + 226, footer() + 22, 0xF0101A20);
        g.fill(x - 6, y + 22, x + 226, y + 23, Hud.ACCENT);
        g.drawTextWithShadow(textRenderer, module.toUpperCase(), x, y + 8, Hud.GOLD);

        List<Settings.Option> options = Settings.options(module);
        for (int i = 0; i < options.size(); i++) {
            Settings.Option o = options.get(i);
            String value = Settings.get(module, o.key());
            int ry = rowY(i);
            g.fill(x, ry, x + 220, ry + 16, inside(mx, my, x, ry, 220, 16) ? 0xFF244049 : 0xFF182830);
            g.drawTextWithShadow(textRenderer, o.title(), x + 6, ry + 4, Hud.WHITE);
            int color = o.key().equals("text") || o.key().equals("accent") ? Settings.color(value) : Hud.ACCENT;
            String shown = "< " + value + " >";
            g.drawTextWithShadow(textRenderer, shown, x + 214 - textRenderer.getWidth(shown), ry + 4, color);
        }
        button(g, "RESET", x, mx, my);
        button(g, "BACK", x + 114, mx, my);
        g.getMatrices().popMatrix();

        // Live preview beside the panel when there is room for it.
        if (client.player != null && width >= 460 && java.util.List.of(Hud.ELEMENTS).contains(module)) Hud.draw(g, client, module, 8, 8, true);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int step = click.button() == 1 ? -1 : 1;
        List<Settings.Option> options = Settings.options(module);
        for (int i = 0; i < options.size(); i++) {
            if (inside(mx, my, left(), rowY(i), 220, 16)) {
                Settings.cycle(module, options.get(i), step);
                return true;
            }
        }
        if (inside(mx, my, left(), footer(), 106, 18)) {
            Settings.reset(module);
            return true;
        }
        if (inside(mx, my, left() + 114, footer(), 106, 18)) {
            close();
            return true;
        }
        return false;
    }

    @Override
    public void close() { client.setScreen(parent); }
}
