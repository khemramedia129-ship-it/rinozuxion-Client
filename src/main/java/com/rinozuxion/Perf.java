package com.rinozuxion;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticlesMode;

/** Zoom, crosshair and the performance switches. */
public final class Perf {
    static KeyBinding zoomKey;

    public static float zoomFactor() {
        float target = 1;
        if (Modules.on("Zoom") && zoomKey != null && zoomKey.isPressed())
            target = Float.parseFloat(Settings.get("Zoom", "level").replace("x", ""));
        if (!Settings.is("Zoom", "smooth")) return target;
        return Anim.to("zoom", target);
    }

    public static boolean cull(Entity entity, double camX, double camY, double camZ) {
        if (!Modules.on("Entity Culling") || entity instanceof PlayerEntity) return false;
        double max = Integer.parseInt(Settings.get("Entity Culling", "distance"));
        return entity.squaredDistanceTo(camX, camY, camZ) > max * max;
    }

    public static boolean dropParticle() {
        if (!Modules.on("Particle Reduction")) return false;
        int remove = Integer.parseInt(Settings.get("Particle Reduction", "remove").replace("%", ""));
        return Math.random() * 100 < remove;
    }

    public static boolean freezeTextures() { return Modules.on("Animation Optimizer"); }

    /** Lowers a few video settings while FPS Optimizer is on, and puts them back afterwards. */
    static void tick(MinecraftClient mc) {
        String saved = Settings.value("opt.previous", "");
        var o = mc.options;
        if (Modules.on("FPS Optimizer") && saved.isEmpty()) {
            Settings.put("opt.previous", o.getCloudRenderMode().getValue().name() + "," + o.getEntityShadows().getValue()
                    + "," + o.getParticles().getValue().name() + "," + o.getBiomeBlendRadius().getValue());
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityShadows().setValue(false);
            o.getParticles().setValue(ParticlesMode.DECREASED);
            o.getBiomeBlendRadius().setValue(0);
            o.write();
        } else if (!Modules.on("FPS Optimizer") && !saved.isEmpty()) {
            String[] p = saved.split(",");
            o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(p[0]));
            o.getEntityShadows().setValue(Boolean.parseBoolean(p[1]));
            o.getParticles().setValue(ParticlesMode.valueOf(p[2]));
            o.getBiomeBlendRadius().setValue(Integer.parseInt(p[3]));
            o.write();
            Settings.put("opt.previous", "");
        }
    }

    static void crosshair(DrawContext g) {
        int cx = g.getScaledWindowWidth() / 2, cy = g.getScaledWindowHeight() / 2;
        int color = Settings.color(Settings.get("Crosshair", "color"));
        int len = Integer.parseInt(Settings.get("Crosshair", "length"));
        int gap = Integer.parseInt(Settings.get("Crosshair", "gap"));
        int t = Integer.parseInt(Settings.get("Crosshair", "thickness"));
        int a = cx - t / 2, b = cy - t / 2;
        String shape = Settings.get("Crosshair", "shape");
        if (shape.equals("Circle")) {
            int r = len + gap;
            for (int i = 0; i < 48; i++) {
                double angle = i * Math.PI / 24;
                int x = a + (int) Math.round(Math.cos(angle) * r), y = b + (int) Math.round(Math.sin(angle) * r);
                g.fill(x, y, x + t, y + t, color);
            }
        }
        if (shape.equals("Cross") || shape.equals("T")) {
            g.fill(a - gap - len, b, a - gap, b + t, color);
            g.fill(a + t + gap, b, a + t + gap + len, b + t, color);
            g.fill(a, b + t + gap, a + t, b + t + gap + len, color);
            if (shape.equals("Cross")) g.fill(a, b - gap - len, a + t, b - gap, color);
        }
        if (shape.equals("Dot") || Settings.is("Crosshair", "dot")) g.fill(a, b, a + t, b + t, color);
    }
}
