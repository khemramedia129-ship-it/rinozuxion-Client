package com.rinozuxion;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.text.Text;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MainMenu extends Screen {
    private static final String[] ITEMS = {"SINGLEPLAYER", "MULTIPLAYER", "MODS", "OPTIONS", "REALMS", "QUIT GAME"};
    private static final String[] THEMES = {"RUBY", "JADE", "FROST"};
    private static final int[] ACCENTS = {0xFFFF6A4D, 0xFF4DE39A, 0xFF7FD4FF};
    private static final int[] FACES = {0xE0451218, 0xE00F3A2A, 0xE0143250};
    private static int theme = loadTheme();

    public MainMenu() { super(Text.literal("Rinozuxion Client")); }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("rinozuxion-theme.txt"); }

    private static int loadTheme() {
        try {
            if (Files.exists(file()))
                return Math.floorMod(Integer.parseInt(Files.readString(file()).trim()), THEMES.length);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Rinozuxion: could not load theme: " + e.getMessage());
        }
        return 0;
    }

    private int bw() { return Math.min(170, width / 3); }
    private int bx() { return Math.max(12, width / 16); }
    private int step() { return Math.min(26, (height - 84) / ITEMS.length); }
    private int by(int i) { return 66 + i * step(); }
    private int tabX(int i) { return width - 8 - (THEMES.length - i) * 46; }

    @Override
    protected void init() {
        int h = (int) (height * 0.68), w = h / 2;
        PlayerSkinWidget skin = new PlayerSkinWidget(w, h, client.getLoadedEntityModels(),
                client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false));
        skin.setPosition((int) (width * 0.68) - w / 2, height - h - height / 12);
        addDrawableChild(skin);
    }

    @Override
    public void renderBackground(DrawContext g, int mx, int my, float delta) {
        float scale = Math.max(width / 960f, height / 540f);
        int w = (int) Math.ceil(960 * scale), h = (int) Math.ceil(540 * scale);
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Rinozuxion.id("textures/bg_" + theme + ".png"),
                (width - w) / 2, (height - h) / 2, 0, 0, w, h, 960, 540, 960, 540);
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int lw = bw(), lh = lw / 4;
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Rinozuxion.id("textures/logo.png"),
                bx(), 14, 0, 0, lw, lh, 800, 200, 800, 200);

        for (int i = 0; i < ITEMS.length; i++) {
            int x = bx(), y = by(i), w = bw(), h = step() - 4;
            boolean hover = mx >= x && mx < x + w && my >= y && my < y + h;
            if (hover) x += 4;
            // Minecraft-style block button: black edge, light top, dark bottom.
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
            g.fill(x, y, x + w, y + h, hover ? ACCENTS[theme] : FACES[theme]);
            g.fill(x, y, x + w, y + 1, 0x70FFFFFF);
            g.fill(x, y + h - 2, x + w, y + h, 0x80000000);
            g.fill(x + 3, y + 3, x + 6, y + h - 4, ACCENTS[theme]);
            g.drawTextWithShadow(textRenderer, ITEMS[i],
                    x + (w - textRenderer.getWidth(ITEMS[i])) / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        }

        for (int i = 0; i < THEMES.length; i++) {
            g.fill(tabX(i), 8, tabX(i) + 44, 24, 0xB0000000);
            if (i == theme) g.fill(tabX(i), 22, tabX(i) + 44, 24, ACCENTS[i]);
            g.drawTextWithShadow(textRenderer, THEMES[i],
                    tabX(i) + (44 - textRenderer.getWidth(THEMES[i])) / 2, 12, i == theme ? ACCENTS[i] : 0xFFFFFFFF);
        }
        g.fill(width - 100, 28, width - 8, 44, 0xB0000000);
        g.drawTextWithShadow(textRenderer, "VANILLA MENU", width - 54 - textRenderer.getWidth("VANILLA MENU") / 2, 32,
                mx >= width - 100 && mx < width - 8 && my >= 28 && my < 44 ? ACCENTS[theme] : 0xFFFFFFFF);
        g.drawTextWithShadow(textRenderer, "Rinozuxion Client 0.3.0 / Fabric 1.21.11", bx(), height - 12, 0xFFDDDDDD);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        if (mx >= width - 100 && mx < width - 8 && my >= 28 && my < 44) {
            Settings.setVanillaMenu(true);
            client.setScreen(new net.minecraft.client.gui.screen.TitleScreen());
            return true;
        }
        for (int i = 0; i < THEMES.length; i++) {
            if (mx >= tabX(i) && mx < tabX(i) + 44 && my >= 8 && my < 24) {
                theme = i;
                try {
                    Files.writeString(file(), "" + i);
                } catch (IOException e) {
                    System.err.println("Rinozuxion: could not save theme: " + e.getMessage());
                }
                return true;
            }
        }
        for (int i = 0; i < ITEMS.length; i++) {
            if (mx < bx() || mx >= bx() + bw() || my < by(i) || my >= by(i) + step() - 4) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new ModuleScreen(this));
                case 3 -> client.setScreen(new OptionsScreen(this, client.options));
                case 4 -> client.setScreen(new RealmsMainScreen(this));
                default -> client.scheduleStop();
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
