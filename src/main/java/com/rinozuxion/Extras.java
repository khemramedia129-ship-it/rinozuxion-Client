package com.rinozuxion;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import java.util.ArrayList;
import java.util.List;

/** Fullbright, color filter, hotbar style, damage numbers and hit particles. */
public final class Extras {
    private static LivingEntity target;
    private static float health;
    private static int watch;
    private static boolean gaveVision;
    private record Popup(String text, long born, int offset) {}
    private static final List<Popup> popups = new ArrayList<>();

    static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!world.isClient()) return ActionResult.PASS;
            if (entity instanceof LivingEntity living) {
                target = living;
                health = living.getHealth();
                watch = 12;
            }
            if (Modules.on("Hit Particles")) {
                var type = switch (Settings.get("Hit Particles", "type")) {
                    case "Magic" -> ParticleTypes.ENCHANTED_HIT;
                    case "Hearts" -> ParticleTypes.HEART;
                    case "Flame" -> ParticleTypes.FLAME;
                    default -> ParticleTypes.CRIT;
                };
                mc.particleManager.addEmitter(entity, type);
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.addFirst(Rinozuxion.id("filter"), (g, tick) -> filter(g));
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, vanilla -> (g, tick) -> {
            if (Modules.on("Custom Hotbar")) behindHotbar(g);
            vanilla.render(g, tick);
            if (Modules.on("Custom Hotbar")) selectedSlot(g);
        });
        HudElementRegistry.addLast(Rinozuxion.id("damage"), (g, tick) -> damage(g));
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            gaveVision = false;
            return;
        }
        // Fullbright is night vision that exists only on your side.
        if (Modules.on("Fullbright")) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                        StatusEffectInstance.INFINITE, 0, false, false, false));
                gaveVision = true;
            }
        } else if (gaveVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }
        if (target != null && watch-- > 0) {
            float lost = health - target.getHealth();
            if (lost > 0.01f) {
                popups.add(new Popup(String.format("-%.1f", lost), System.currentTimeMillis(), (int) (Math.random() * 40) - 20));
                target = null;
            }
        }
    }

    private static void filter(DrawContext g) {
        if (!Modules.on("Color Filter")) return;
        int alpha = Integer.parseInt(Settings.get("Color Filter", "strength").replace("%", "")) * 255 / 100;
        int rgb = Settings.color(Settings.get("Color Filter", "color")) & 0xFFFFFF;
        g.fill(0, 0, g.getScaledWindowWidth(), g.getScaledWindowHeight(), (alpha << 24) | rgb);
    }

    private static void behindHotbar(DrawContext g) {
        int x = g.getScaledWindowWidth() / 2 - 94, y = g.getScaledWindowHeight() - 25;
        g.fill(x, y, x + 188, y + 25, 0x90081A1F);
        g.fill(x, y, x + 188, y + 1, Settings.color(Settings.get("Custom Hotbar", "color")));
    }

    private static void selectedSlot(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        int x = g.getScaledWindowWidth() / 2 - 92 + mc.player.getInventory().getSelectedSlot() * 20;
        int y = g.getScaledWindowHeight() - 23;
        int color = Settings.color(Settings.get("Custom Hotbar", "color"));
        g.fill(x, y, x + 24, y + 2, color);
        g.fill(x, y + 22, x + 24, y + 23, color);
        g.fill(x, y, x + 2, y + 23, color);
        g.fill(x + 22, y, x + 24, y + 23, color);
    }

    private static void damage(DrawContext g) {
        long now = System.currentTimeMillis();
        popups.removeIf(p -> now - p.born() > 900);
        if (!Modules.on("Damage Indicators")) return;
        var font = MinecraftClient.getInstance().textRenderer;
        int color = Settings.color(Settings.get("Damage Indicators", "color")) & 0xFFFFFF;
        for (Popup p : popups) {
            float age = (now - p.born()) / 900f;
            int alpha = Math.max(8, (int) (255 * (1 - age)));
            g.drawTextWithShadow(font, p.text(), g.getScaledWindowWidth() / 2 + p.offset(),
                    g.getScaledWindowHeight() / 2 - 14 - (int) (age * 24), (alpha << 24) | color);
        }
    }
}
