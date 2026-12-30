package com.rinozuxion;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.text.Text;

/** Modern, centred home screen with frosted cards over a layered landscape. */
public class MainMenu extends Screen {
    private static final String[] NAMES = {"Singleplayer", "Multiplayer", "Mods", "Settings", "Quit"};
    private static final String[] HINTS = {"Jump into your worlds", "Play with friends", "", "", ""};
    private static final String[] ICONS = {"single", "multi", "mods", "settings", "quit"};
    private static final String[] ACCENTS = {"Teal", "Purple", "Gold", "Pink", "Red", "Blue", "Rainbow"};
    private final long opened = System.currentTimeMillis();

    public MainMenu() { super(Text.literal("Rinozuxion Client")); }

    private int accent() { return Settings.color(Settings.value("menu.accent", "Teal")) & 0xFFFFFF; }
    // Your character has its own column on the right; the buttons are centred in the rest.
    private int skinW() { return Math.min(width / 4, (int) (height * 0.34)); }
    private int total() { return Math.min(340, width - skinW() - 36); }
    private int left() { return (width - total() - skinW() - 12) / 2; }
    private int middle() { return left() + total() / 2; }
    private int skinX() { return left() + total() + 12; }
    private int top() { return Math.max(84, height / 2 - 24); }

    /** x, y, width and height of a button. */
    private int[] box(int i) {
        if (i < 2) {
            int w = (total() - 8) / 2;
            return new int[]{left() + i * (w + 8), top(), w, 64};
        }
        int w = (total() - 16) / 3;
        return new int[]{left() + (i - 2) * (w + 8), top() + 72, w, 30};
    }

    private static boolean inside(double mx, double my, int[] b) {
        return mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3];
    }

    private void layer(DrawContext g, String name, float shiftX, float shiftY) {
        float scale = Math.max((width + 32) / 1920f, (height + 20) / 1080f);
        g.getMatrices().pushMatrix();
        g.getMatrices().translate((width - 1920 * scale) / 2 + shiftX, (height - 1080 * scale) / 2 + shiftY);
        g.getMatrices().scale(scale, scale);
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Rinozuxion.id("textures/" + name + ".png"),
                0, 0, 0, 0, 1920, 1080, 1920, 1080);
        g.getMatrices().popMatrix();
    }

    @Override
    protected void init() {
        int w = skinW(), h = w * 2;
        PlayerSkinWidget skin = new PlayerSkinWidget(w, h, client.getLoadedEntityModels(),
                client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false));
        skin.setPosition(skinX(), top() + 102 - h);
        addDrawableChild(skin);
    }

    @Override
    public void renderBackground(DrawContext g, int mx, int my, float delta) {
        float px = (mx - width / 2f) / Math.max(1, width), py = (my - height / 2f) / Math.max(1, height);
        long now = System.currentTimeMillis();
        layer(g, "sky", -px * 4, -py * 2);
        layer(g, "mid", -px * 10, -py * 4);
        layer(g, "front", -px * 22, -py * 7);
        // Soft glowing dust.
        for (int i = 0; i < 28; i++) {
            float t = ((now / (14000f + i * 260)) + i * 0.618f) % 1;
            int x = (int) ((i * 131.7 % width) + Math.sin(now / 1500.0 + i) * 14);
            int y = (int) (height * (1 - t));
            int size = 2 + i % 3;
            UI.image(g, "circle", x, y, size, size, ((int) (110 * Math.sin(Math.PI * t)) << 24) | accent());
        }
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        int accent = accent();

        // A soft glow under your character, drawn first so the feet stand on it.
        UI.shadow(g, skinX() + 6, top() + 98, skinW() - 12, 6, 10, 0xD0000000 | accent);
        super.render(g, mx, my, delta);

        // Title fades and settles in.
        float in = Math.clamp((now - opened) / 500f, 0f, 1f);
        int alpha = Math.max(8, (int) (255 * in));
        Text title = UI.big("Rinozuxion");
        float scale = Math.min(1, total() / (float) Math.max(1, textRenderer.getWidth(title)));
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(middle() - textRenderer.getWidth(title) * scale / 2, top() - 62 + 8 * (1 - in));
        g.getMatrices().scale(scale, scale);
        g.drawText(textRenderer, title, 0, 0, (alpha << 24) | 0xFFFFFF, false);
        g.getMatrices().popMatrix();
        String sub = "C  L  I  E  N  T";
        UI.text(g, sub, middle() - UI.width(sub) / 2, top() - 22, (alpha << 24) | accent);

        for (int i = 0; i < NAMES.length; i++) button(g, i, mx, my, now, accent);

        chip(g, "Vanilla menu", width - 90, 10, 80, mx, my);
        chip(g, "Accent", width - 150, 10, 54, mx, my);
        String user = client.getSession().getUsername();
        UI.round(g, 10, 10, UI.width(user) + 26, 18, 9, 0x70101425);
        UI.image(g, "circle", 16, 15, 7, 7, 0xFF44E08A);
        UI.text(g, user, 27, 14, 0xFFFFFFFF);
        String footer = "Rinozuxion 1.2  •  Fabric 1.21.11";
        UI.text(g, footer, width / 2 - UI.width(footer) / 2, height - 14, 0x99FFFFFF);
    }

    private void button(DrawContext g, int i, int mx, int my, long now, int accent) {
        int[] b = box(i);
        float in = Math.clamp((now - opened - 100 - i * 70) / 400f, 0f, 1f);
        float ease = 1 - (1 - in) * (1 - in) * (1 - in);
        if (ease <= 0) return;
        float h = Anim.to("menu:" + i, inside(mx, my, b) ? 1 : 0);
        int x = b[0], y = b[1] + Math.round(24 * (1 - ease) - 3 * h), w = b[2], height = b[3];
        int a = Math.round(255 * ease);

        UI.shadow(g, x, y + 4, w, height, 10, ((int) (110 * ease) << 24));
        if (h > 0.02f) UI.shadow(g, x, y, w, height, 14, ((int) (170 * h) << 24) | accent);
        // A thin light border with a frosted fill inside it.
        UI.round(g, x, y, w, height, 10, ((int) ((36 + 120 * h) * ease) << 24) | (h > 0.5f ? accent : 0xFFFFFF));
        UI.round(g, x + 1, y + 1, w - 2, height - 2, 9, ((int) (205 * ease) << 24) | 0x11152B);
        if (h > 0.02f) UI.round(g, x + 1, y + 1, w - 2, height - 2, 9, ((int) (46 * h) << 24) | accent);

        int white = (Math.max(8, a) << 24) | 0xFFFFFF;
        if (i < 2) {
            UI.round(g, x + 10, y + 10, 24, 24, 8, (Math.round(a * 0.22f) << 24) | accent);
            UI.image(g, ICONS[i], x + 14, y + 14, 16, 16, (a << 24) | accent);
            UI.text(g, NAMES[i], x + 10, y + 39, white);
            UI.text(g, UI.trim(HINTS[i], w - 14), x + 10, y + 50, (Math.max(8, a * 2 / 3) << 24) | 0xAEB7D4);
            UI.text(g, "›", x + w - 16 + Math.round(3 * h), y + 14, white);
        } else {
            int content = 14 + 6 + UI.width(NAMES[i]);
            int start = x + (w - content) / 2;
            UI.image(g, ICONS[i], start, y + 8, 14, 14, white);
            UI.text(g, NAMES[i], start + 20, y + 11, white);
        }
    }

    private void chip(DrawContext g, String s, int x, int y, int w, int mx, int my) {
        boolean hover = inside(mx, my, new int[]{x, y, w, 18});
        UI.round(g, x, y, w, 18, 9, hover ? 0xC0000000 | accent() : 0x70101425);
        UI.text(g, s, x + (w - UI.width(s)) / 2, y + 4, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        if (inside(mx, my, new int[]{width - 90, 10, 80, 18})) {
            Settings.setVanillaMenu(true);
            client.setScreen(new TitleScreen());
            return true;
        }
        if (inside(mx, my, new int[]{width - 150, 10, 54, 18})) {
            int i = java.util.List.of(ACCENTS).indexOf(Settings.value("menu.accent", "Teal"));
            Settings.put("menu.accent", ACCENTS[(i + 1) % ACCENTS.length]);
            return true;
        }
        for (int i = 0; i < NAMES.length; i++) {
            if (!inside(mx, my, box(i))) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new ModuleScreen(this));
                case 3 -> client.setScreen(new OptionsScreen(this, client.options));
                default -> client.scheduleStop();
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
