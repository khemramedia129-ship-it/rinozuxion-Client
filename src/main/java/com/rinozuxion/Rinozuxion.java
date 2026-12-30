package com.rinozuxion;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Rinozuxion implements ClientModInitializer {
    public static double lastReach;
    public static long lastHit;
    private static double lastX, lastZ;

    public static Identifier id(String path) { return Identifier.of("rinozuxion", path); }

    @Override
    public void onInitializeClient() {
        Modules.load();
        Cosmetics.register();
        Extras.register();
        KeyBinding.Category category = KeyBinding.Category.create(id("main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rinozuxion.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, category));

        HudElementRegistry.addLast(id("hud"), Hud::render);
        Perf.zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rinozuxion.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, tick) -> {
            var mc = net.minecraft.client.MinecraftClient.getInstance();
            if (Modules.on("Crosshair") && mc.options.getPerspective().isFirstPerson()) Perf.crosshair(g);
            else vanilla.render(g, tick);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) {
                Vec3d eye = player.getEyePos();
                Box b = entity.getBoundingBox();
                Vec3d near = new Vec3d(MathHelper.clamp(eye.x, b.minX, b.maxX),
                        MathHelper.clamp(eye.y, b.minY, b.maxY), MathHelper.clamp(eye.z, b.minZ, b.maxZ));
                lastReach = eye.distanceTo(near);
                if (System.currentTimeMillis() - lastHit > Settings.get("Combo", "reset").charAt(0) % 48 * 1000L) Hud.combo = 0;
                Hud.combo++;
                lastHit = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });

        // A way back from the vanilla title screen.
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen && Settings.vanillaMenu()) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Rinozuxion Menu"),
                        b -> Settings.setVanillaMenu(false)).dimensions(w - 108, 8, 100, 20).build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                Hud.speed = Math.hypot(client.player.getX() - lastX, client.player.getZ() - lastZ) * 20;
                lastX = client.player.getX();
                lastZ = client.player.getZ();
                if (client.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > Settings.get("Combo", "reset").charAt(0) % 48 * 1000L) Hud.combo = 0;
            }
            Perf.tick(client);
            Extras.tick(client);
            Friends.tick(client);
            while (menu.wasPressed()) client.setScreen(new ModuleScreen(null));
            if (client.currentScreen instanceof TitleScreen && client.getOverlay() == null && !Settings.vanillaMenu()) {
                client.setScreen(new MainMenu());
            }
            if (Modules.on("Toggle Sprint") && client.player != null && client.options.forwardKey.isPressed()) {
                client.options.sprintKey.setPressed(true);
            }
        });
    }
}
