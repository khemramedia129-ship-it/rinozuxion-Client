package com.rinozuxion;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.ArrayDeque;

public final class Hud {
    static final int PANEL = 0xB0081A1F, ACCENT = 0xFF2FE0C2, GOLD = 0xFFF2C14E, WHITE = 0xFFFFFFFF;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    public static void render(DrawContext g, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        long now = System.currentTimeMillis();
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.removeFirst();

        int y = 6;
        if (Modules.on("FPS")) y = chip(g, mc, "FPS", "" + mc.getCurrentFps(), y);
        if (Modules.on("CPS")) y = chip(g, mc, "CPS", "" + clicks.size(), y);
        if (Modules.on("Ping") && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = chip(g, mc, "PING", entry.getLatency() + " ms", y);
        }
        if (Modules.on("Coordinates"))
            y = chip(g, mc, "XYZ", String.format("%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), y);
        if (Modules.on("Reach Display") && now - Rinozuxion.lastHit < 3000)
            y = chip(g, mc, "REACH", String.format("%.2f", Rinozuxion.lastReach), y);

        if (Modules.on("Keystrokes")) {
            var o = mc.options;
            int x = 6, top = y + 4;
            key(g, mc, o.forwardKey, "W", x + 22, top, 20);
            key(g, mc, o.leftKey, "A", x, top + 22, 20);
            key(g, mc, o.backKey, "S", x + 22, top + 22, 20);
            key(g, mc, o.rightKey, "D", x + 44, top + 22, 20);
            key(g, mc, o.jumpKey, "SPACE", x, top + 44, 64);
        }

        if (Modules.on("Armor Status")) {
            int x = g.getScaledWindowWidth() - 46, ay = g.getScaledWindowHeight() / 2 - 40;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                g.fill(x - 2, ay - 1, x + 42, ay + 17, PANEL);
                g.drawItem(s, x, ay);
                if (s.isDamageable())
                    g.drawTextWithShadow(mc.textRenderer, "" + (s.getMaxDamage() - s.getDamage()), x + 19, ay + 4, WHITE);
                ay += 20;
            }
        }
    }

    private static int chip(DrawContext g, MinecraftClient mc, String label, String value, int y) {
        int lw = mc.textRenderer.getWidth(label);
        int w = lw + mc.textRenderer.getWidth(value) + 18;
        g.fill(6, y, 6 + w, y + 14, PANEL);
        g.fill(6, y, 8, y + 14, ACCENT);
        g.drawTextWithShadow(mc.textRenderer, label, 12, y + 3, ACCENT);
        g.drawTextWithShadow(mc.textRenderer, value, 18 + lw, y + 3, WHITE);
        return y + 16;
    }

    private static void key(DrawContext g, MinecraftClient mc, KeyBinding k, String text, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isPressed() ? ACCENT : PANEL);
        g.drawTextWithShadow(mc.textRenderer, text, x + (w - mc.textRenderer.getWidth(text)) / 2, y + 6,
                k.isPressed() ? GOLD : WHITE);
    }
}
