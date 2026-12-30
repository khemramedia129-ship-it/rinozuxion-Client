package com.rinozuxion;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

/** The home screen: one picture, with glowing hit areas over the buttons painted on it. */
public class MainMenu extends Screen {
    // Positions are measured on a 592 x 333 version of the picture.
    private static final float ART_W = 592, ART_H = 333, BUTTON_X = 218.5f, BUTTON_W = 157, BUTTON_H = 23.5f;
    private static final float[] BUTTON_Y = {165, 195.5f, 225.5f, 255.5f, 285.5f};

    public MainMenu() { super(Text.literal("Rinozuxion Client")); }

    // Fit the whole logo and every button on screen, whatever the window shape.
    private float scale() { return Math.min(width / 508f, height / ART_H); }
    private float originX() { return (width - ART_W * scale()) / 2; }
    private float originY() { return (height - ART_H * scale()) / 2; }

    private int hovered(double mx, double my) {
        double x = (mx - originX()) / scale(), y = (my - originY()) / scale();
        for (int i = 0; i < BUTTON_Y.length; i++)
            if (x >= BUTTON_X && x < BUTTON_X + BUTTON_W && y >= BUTTON_Y[i] && y < BUTTON_Y[i] + BUTTON_H) return i;
        return -1;
    }

    private boolean onVanilla(double mx, double my) { return mx >= width - 92 && mx < width - 8 && my >= 8 && my < 24; }

    @Override
    public void renderBackground(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xFF050B18);
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(originX(), originY());
        g.getMatrices().scale(scale(), scale());
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Rinozuxion.id("textures/home.png"),
                0, 0, 0, 0, 592, 333, 1776, 999, 1776, 999);
        g.getMatrices().popMatrix();
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(originX(), originY());
        g.getMatrices().scale(scale(), scale());
        int hover = hovered(mx, my);
        float pulse = 0.85f + 0.15f * (float) Math.sin(System.currentTimeMillis() / 220.0);
        for (int i = 0; i < BUTTON_Y.length; i++) {
            float glow = Anim.to("home:" + i, i == hover ? 1 : 0);
            if (glow < 0.02f) continue;
            g.getMatrices().pushMatrix();
            g.getMatrices().translate(BUTTON_X, BUTTON_Y[i]);
            int w = Math.round(BUTTON_W), h = Math.round(BUTTON_H);
            // Soft halo: rings that get fainter the further they are from the button.
            for (int r = 7; r >= 1; r--) ring(g, -r, -r, w + 2 * r, h + 2 * r, alpha(glow * pulse * (8 - r) / 14f));
            ring(g, 0, 0, w, h, alpha(glow));
            g.fill(1, 1, w - 1, h - 1, alpha(glow * 0.16f));
            g.getMatrices().popMatrix();
        }
        g.getMatrices().popMatrix();

        g.fill(width - 92, 8, width - 8, 24, 0xB0000000);
        g.drawTextWithShadow(textRenderer, "VANILLA MENU", width - 50 - textRenderer.getWidth("VANILLA MENU") / 2, 12,
                onVanilla(mx, my) ? Hud.ACCENT : 0xFFFFFFFF);
    }

    private static int alpha(float a) { return (Math.round(Math.min(1, a) * 255) << 24) | 0x2FF0FF; }

    private static void ring(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 1, y + h - 2, color);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + 1, x + 2, y + 2, color);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        if (onVanilla(click.x(), click.y())) {
            Settings.setVanillaMenu(true);
            client.setScreen(new TitleScreen());
            return true;
        }
        switch (hovered(click.x(), click.y())) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new ModuleScreen(this));
            case 3 -> client.setScreen(new OptionsScreen(this, client.options));
            case 4 -> client.scheduleStop();
            default -> { return super.mouseClicked(click, doubled); }
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
