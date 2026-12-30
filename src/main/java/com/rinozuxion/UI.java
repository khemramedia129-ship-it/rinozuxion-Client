package com.rinozuxion;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;

/** Smooth drawing: a real font, anti-aliased rounded boxes, soft shadows and icons. */
public final class UI {
    private static final StyleSpriteSource FONT = new StyleSpriteSource.Font(Rinozuxion.id("ui"));
    private static final StyleSpriteSource TITLE = new StyleSpriteSource.Font(Rinozuxion.id("title"));

    static Text of(String s) { return Text.literal(s).styled(style -> style.withFont(FONT)); }
    static Text big(String s) { return Text.literal(s).styled(style -> style.withFont(TITLE)); }
    static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(of(s)); }

    static void text(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, of(s), x, y, color, false);
    }

    static String trim(String s, int max) {
        while (!s.isEmpty() && width(s) > max) s = s.substring(0, s.length() - 1);
        return s;
    }

    static void image(DrawContext g, String name, int x, int y, int w, int h, int color) {
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Rinozuxion.id("textures/ui/" + name + ".png"),
                x, y, 0, 0, w, h, 64, 64, 64, 64, color);
    }

    static void round(DrawContext g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        var circle = Rinozuxion.id("textures/ui/circle.png");
        for (int cy = 0; cy < 2; cy++)
            for (int cx = 0; cx < 2; cx++)
                g.drawTexture(RenderPipelines.GUI_TEXTURED, circle, x + cx * (w - r), y + cy * (h - r),
                        cx * 32, cy * 32, r, r, 32, 32, 64, 64, color);
        g.fill(x + r, y, x + w - r, y + r, color);
        g.fill(x, y + r, x + w, y + h - r, color);
        g.fill(x + r, y + h - r, x + w - r, y + h, color);
    }

    /** Soft shadow or glow reaching {@code size} pixels outside the box. */
    static void shadow(DrawContext g, int x, int y, int w, int h, int size, int color) {
        var tex = Rinozuxion.id("textures/ui/shadow.png");
        int[] xs = {x - size, x + size, x + w - size}, ws = {size * 2, Math.max(0, w - size * 2), size * 2};
        int[] ys = {y - size, y + size, y + h - size}, hs = {size * 2, Math.max(0, h - size * 2), size * 2};
        int[] src = {0, 40, 48}, len = {48, 16, 48};
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (ws[i] > 0 && hs[j] > 0)
                    g.drawTexture(RenderPipelines.GUI_TEXTURED, tex, xs[i], ys[j], src[i], src[j],
                            ws[i], hs[j], len[i], len[j], 96, 96, color);
    }
}
