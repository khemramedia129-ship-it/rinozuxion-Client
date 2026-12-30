package com.rinozuxion;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import java.util.List;
import java.util.Map;

public class ModuleScreen extends Screen {
    private static final String[] TABS = {"ALL", "PVP", "PLAYER", "INFO", "PERF", "FAV"};
    private static final List<String> PERF = List.of("FPS Optimizer", "Entity Culling", "Particle Reduction",
            "Animation Optimizer", "Chunk Display", "Memory Monitor", "Performance Graph", "Memory");
    private static final List<String> PVP = List.of("CPS", "Reach Display", "Keystrokes", "Armor Status", "Combo", "Potion HUD");
    private static final List<String> PLAYER = List.of("Coordinates", "Toggle Sprint", "Speed", "Direction", "Biome", "Held Item");
    private static final Map<String, Item> ICONS = Map.ofEntries(
            Map.entry("FPS", Items.SPYGLASS), Map.entry("CPS", Items.STONE_BUTTON), Map.entry("Ping", Items.ENDER_PEARL),
            Map.entry("Coordinates", Items.FILLED_MAP), Map.entry("Reach Display", Items.FISHING_ROD),
            Map.entry("Keystrokes", Items.OAK_BUTTON), Map.entry("Armor Status", Items.DIAMOND_CHESTPLATE),
            Map.entry("Toggle Sprint", Items.LEATHER_BOOTS), Map.entry("Clock", Items.CLOCK),
            Map.entry("Memory", Items.REDSTONE), Map.entry("Speed", Items.SUGAR), Map.entry("Direction", Items.COMPASS),
            Map.entry("Biome", Items.GRASS_BLOCK), Map.entry("Day Counter", Items.SUNFLOWER),
            Map.entry("Session Time", Items.REPEATER), Map.entry("Held Item", Items.BUNDLE),
            Map.entry("Combo", Items.IRON_SWORD),
            Map.entry("Fullbright", Items.TORCH), Map.entry("Color Filter", Items.PINK_DYE),
            Map.entry("Custom Hotbar", Items.ITEM_FRAME), Map.entry("Damage Indicators", Items.REDSTONE_TORCH),
            Map.entry("Hit Particles", Items.BLAZE_POWDER), Map.entry("Friend Notifications", Items.BELL),
            Map.entry("Chat Formatting", Items.WRITABLE_BOOK),
            Map.entry("Potion Status", Items.BREWING_STAND), Map.entry("Crosshair", Items.TARGET),
            Map.entry("Zoom", Items.ENDER_EYE), Map.entry("FPS Optimizer", Items.FIREWORK_ROCKET),
            Map.entry("Entity Culling", Items.ZOMBIE_HEAD), Map.entry("Particle Reduction", Items.GUNPOWDER),
            Map.entry("Animation Optimizer", Items.PAINTING), Map.entry("Chunk Display", Items.MAP),
            Map.entry("Memory Monitor", Items.COMPARATOR), Map.entry("Performance Graph", Items.GLOWSTONE_DUST), Map.entry("Potion HUD", Items.POTION));
    static final int BLUE = 0xFF0A6FBE, BRIGHT = 0xFF0C9BFF, DARK = 0xFF101217, BODY = 0xF5272A30, GREY = 0xFF9AA3AD;

    private final Screen parent;
    private final long opened = System.currentTimeMillis();
    private boolean cosmetics;
    private int tab, scroll;
    private String query = "";
    private TextFieldWidget search;

    public ModuleScreen(Screen parent) {
        super(Text.literal("Rinozuxion Modules"));
        this.parent = parent;
    }

    private int pw() { return Math.min(440, width - 8); }
    private int ph() { return Math.min(260, height - 8); }
    private int px() { return (width - pw()) / 2; }
    private int py() { return (height - ph()) / 2; }
    private int mx0() { return px() + 82; }
    private int mw() { return pw() - 82; }
    private int gridY() { return py() + 48; }
    private int gridH() { return ph() - 52; }
    private int cardW() { return (mw() - 8 - 8) / 3; }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, px() + pw() - 118, py() + 11, 106, 12, Text.literal("Search"));
        search.setDrawsBackground(false);
        search.setPlaceholder(Text.literal("Search modules"));
        search.setText(query);
        search.setChangedListener(s -> { query = s; scroll = 0; });
        search.visible = !cosmetics;
        addDrawableChild(search);
    }

    private List<String> shown() {
        return Modules.ALL.keySet().stream()
                .filter(n -> n.toLowerCase().contains(query.toLowerCase()))
                .filter(n -> switch (tab) {
                    case 1 -> PVP.contains(n);
                    case 2 -> PLAYER.contains(n);
                    case 3 -> !PVP.contains(n) && !PLAYER.contains(n) && !PERF.contains(n);
                    case 4 -> PERF.contains(n);
                    case 5 -> favorite(n);
                    default -> true;
                }).toList();
    }

    private static boolean favorite(String name) { return Settings.value("fav." + name, "no").equals("yes"); }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    static void round(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    private void center(DrawContext g, String s, int cx, int y, int color) {
        g.drawTextWithShadow(textRenderer, s, cx - textRenderer.getWidth(s) / 2, y, color);
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        float t = 1 - Math.min(1, (System.currentTimeMillis() - opened) / 200f);
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(0, t * t * 30);

        round(g, px(), py(), 76, ph(), DARK);
        g.drawTextWithShadow(textRenderer, "X", px() + 12, py() + 10, GREY);
        String[] side = {"Modules", "Cosmetics", "Social", Settings.vanillaMenu() ? "Vanilla menu" : "Client menu", "Edit HUD"};
        for (int i = 0; i < side.length; i++) {
            int y = sideY(i);
            boolean active = i == (cosmetics ? 1 : 0);
            if (active || inside(mx, my, px() + 4, y, 68, 20)) round(g, px() + 4, y, 68, 20, 0xFF1D2128);
            if (active) g.fill(px() + 5, y + 4, px() + 7, y + 16, BRIGHT);
            g.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(side[i], 64), px() + 10, y + 6, active ? Hud.WHITE : GREY);
        }

        round(g, mx0(), py(), mw(), ph(), BODY);
        g.drawTextWithShadow(textRenderer, cosmetics ? "Cosmetics" : "Modules", mx0() + 10, py() + 7, Hud.WHITE);
        g.drawTextWithShadow(textRenderer, "Rinozuxion Client", mx0() + 10, py() + 18, GREY);
        if (cosmetics) renderCosmetics(g, mx, my);
        else renderModules(g, mx, my);
        super.render(g, mx, my, delta);
        g.getMatrices().popMatrix();
    }

    private int sideY(int i) { return i == 4 ? py() + ph() - 26 : py() + 30 + i * 24; }
    private int tabW() { return (mw() - 8) / TABS.length; }

    private void renderModules(DrawContext g, int mx, int my) {
        round(g, px() + pw() - 124, py() + 6, 118, 18, DARK);
        round(g, mx0() + 4, py() + 29, mw() - 8, 16, DARK);
        for (int i = 0; i < TABS.length; i++) {
            int x = mx0() + 4 + i * tabW();
            if (i == tab) round(g, x + 2, py() + 31, tabW() - 4, 12, 0xFF2C313A);
            center(g, TABS[i], x + tabW() / 2, py() + 33, i == tab ? Hud.WHITE : GREY);
        }
        round(g, mx0() + 4, gridY(), mw() - 8, gridH(), DARK);
        g.enableScissor(mx0() + 4, gridY() + 2, mx0() + mw() - 4, gridY() + gridH() - 2);
        List<String> names = shown();
        for (int i = 0; i < names.size(); i++) {
            String n = names.get(i);
            int x = cardX(i), y = cardY(i), w = cardW();
            boolean on = Modules.on(n), hover = inside(mx, my, x, y, w, 68);
            float a = Anim.to("card:" + n, on ? 1 : 0);
            round(g, x, y, w, 68, on ? BLUE : hover ? 0xFF1D2128 : 0xFF15181E);
            g.drawTextWithShadow(textRenderer, favorite(n) ? "♥" : "♡", x + 5, y + 5, favorite(n) ? 0xFFFF5C7A : Hud.WHITE);
            g.drawTextWithShadow(textRenderer, "⚙", x + w - 12, y + 5, Hud.WHITE);
            g.drawItem(new ItemStack(ICONS.get(n)), x + w / 2 - 8, y + 10 - (hover ? 2 : 0));
            center(g, textRenderer.trimToWidth(n, w - 6), x + w / 2, y + 33, Hud.WHITE);
            int bw = 46 + Math.round(8 * a);
            round(g, x + (w - bw) / 2, y + 48, bw, 14, on ? BRIGHT : 0xFF262A32);
            center(g, on ? "Enabled" : "Disabled", x + w / 2, y + 51, on ? Hud.WHITE : GREY);
        }
        if (names.isEmpty()) center(g, "Nothing here yet", mx0() + mw() / 2, gridY() + 20, GREY);
        g.disableScissor();
    }

    private int cardX(int i) { return mx0() + 8 + (i % 3) * (cardW() + 4); }
    private int cardY(int i) { return gridY() + 4 + (i / 3) * 72 - scroll; }
    private int hatX(int i) { return mx0() + 8 + i * ((mw() - 12) / 4); }

    private void renderCosmetics(DrawContext g, int mx, int my) {
        Item[] icons = {Items.BARRIER, Items.LEATHER_HELMET, Items.BLACK_WOOL, Items.GOLDEN_HELMET};
        int w = (mw() - 12) / 4 - 4;
        for (int i = 0; i < Cosmetics.HATS.length; i++) {
            boolean on = Settings.value("cos.hat", "None").equals(Cosmetics.HATS[i]);
            round(g, hatX(i), py() + 34, w, 56, on ? BLUE : DARK);
            g.drawItem(new ItemStack(icons[i]), hatX(i) + w / 2 - 8, py() + 44);
            center(g, Cosmetics.HATS[i], hatX(i) + w / 2, py() + 70, Hud.WHITE);
        }
        g.drawTextWithShadow(textRenderer, "Hat color", mx0() + 10, py() + 100, Hud.WHITE);
        for (int i = 0; i < Settings.COLORS.length; i++) {
            boolean on = Settings.value("cos.color", "Red").equals(Settings.COLORS[i]);
            int x = mx0() + 10 + i * 20;
            if (on) round(g, x - 2, py() + 112, 20, 20, Hud.WHITE);
            round(g, x, py() + 114, 16, 16, Settings.color(Settings.COLORS[i]));
        }
        g.drawTextWithShadow(textRenderer, "Press F5 in a world to see your hat.", mx0() + 10, py() + 142, GREY);
        g.drawTextWithShadow(textRenderer, "Only you can see it.", mx0() + 10, py() + 154, GREY);
        g.drawTextWithShadow(textRenderer, "Cape (click again to remove)", mx0() + 10, py() + 170, Hud.WHITE);
        for (int i = 0; i < Settings.COLORS.length; i++) {
            int x = mx0() + 10 + i * 20;
            if (Settings.value("cos.cape", "None").equals(Settings.COLORS[i])) round(g, x - 2, py() + 182, 20, 20, Hud.WHITE);
            round(g, x, py() + 184, 16, 16, Settings.color(Settings.COLORS[i]));
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, (shown().size() + 2) / 3 * 72 + 4 - gridH());
        scroll = Math.clamp((long) (scroll - vertical * 24), 0, max);
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (inside(mx, my, px() + 6, py() + 4, 20, 20)) { close(); return true; }
        for (int i = 0; i < 5; i++) {
            if (!inside(mx, my, px() + 4, sideY(i), 68, 20)) continue;
            if (i < 2) {
                cosmetics = i == 1;
                search.visible = !cosmetics;
            } else if (i == 2) {
                client.setScreen(new FriendsScreen(this));
            } else if (i == 3) {
                Settings.setVanillaMenu(!Settings.vanillaMenu());
                if (client.player == null) client.setScreen(new TitleScreen());
            } else if (client.player != null) {
                client.setScreen(new HudEditor(this));
            }
            return true;
        }
        if (cosmetics) {
            for (int i = 0; i < Cosmetics.HATS.length; i++)
                if (inside(mx, my, hatX(i), py() + 34, (mw() - 12) / 4 - 4, 56)) {
                    Settings.put("cos.hat", Cosmetics.HATS[i]);
                    return true;
                }
            for (int i = 0; i < Settings.COLORS.length; i++)
                if (inside(mx, my, mx0() + 10 + i * 20, py() + 114, 16, 16)) {
                    Settings.put("cos.color", Settings.COLORS[i]);
                    return true;
                }
            for (int i = 0; i < Settings.COLORS.length; i++)
                if (inside(mx, my, mx0() + 10 + i * 20, py() + 184, 16, 16)) {
                    String c = Settings.COLORS[i];
                    Settings.put("cos.cape", Settings.value("cos.cape", "None").equals(c) ? "None" : c);
                    return true;
                }
            return false;
        }
        for (int i = 0; i < TABS.length; i++)
            if (inside(mx, my, mx0() + 4 + i * tabW(), py() + 29, tabW(), 16)) {
                tab = i;
                scroll = 0;
                return true;
            }
        if (inside(mx, my, mx0() + 4, gridY(), mw() - 8, gridH())) {
            List<String> names = shown();
            for (int i = 0; i < names.size(); i++) {
                int x = cardX(i), y = cardY(i), w = cardW();
                if (!inside(mx, my, x, y, w, 68)) continue;
                String n = names.get(i);
                if (inside(mx, my, x, y, 18, 18)) Settings.put("fav." + n, favorite(n) ? "no" : "yes");
                else if (click.button() == 1 || inside(mx, my, x + w - 18, y, 18, 18))
                    client.setScreen(new ModuleSettings(this, n));
                else Modules.toggle(n);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
