package com.rinozuxion;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.*;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

/** Hats drawn on your own player only; other people do not see them. */
public final class Cosmetics extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    static final String[] HATS = {"None", "Cap", "Top Hat", "Crown"};
    private final ModelPart cap, topHat, crown, cape;

    private Cosmetics(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
        cape = build(new float[][]{{-5, 0.5f, 2.3f, 10, 16, 0.8f}});
        // Boxes are {x, y, z, width, height, depth}; the head runs from y=-8 to 0 and faces -z.
        cap = build(new float[][]{{-4.6f, -9.8f, -4.6f, 9.2f, 2.8f, 9.2f}, {-4, -7.8f, -8.8f, 8, 0.8f, 4.2f}, {-1, -10.4f, -1, 2, 0.6f, 2}});
        topHat = build(new float[][]{{-6, -9.4f, -6, 12, 1, 12}, {-4, -15.4f, -4, 8, 6, 8}});
        crown = build(new float[][]{{-4.6f, -10, -4.6f, 9.2f, 2, 9.2f},
                {-4.6f, -12, -4.6f, 2, 2, 2}, {2.6f, -12, -4.6f, 2, 2, 2}, {-4.6f, -12, 2.6f, 2, 2, 2},
                {2.6f, -12, 2.6f, 2, 2, 2}, {-1, -13, -4.6f, 2, 3, 2}});
    }

    private static ModelPart build(float[][] boxes) {
        ModelData data = new ModelData();
        for (int i = 0; i < boxes.length; i++) {
            float[] b = boxes[i];
            data.getRoot().addChild("box" + i,
                    ModelPartBuilder.create().uv(0, 0).cuboid(b[0], b[1], b[2], b[3], b[4], b[5]), ModelTransform.NONE);
        }
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?> player) helper.register(new Cosmetics(player));
        });
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || state.id != mc.player.getId() || state.invisible) return;
        String capeColor = Settings.value("cos.cape", "None");
        // Skip our cape while an elytra or chestplate is worn.
        if (!capeColor.equals("None") && mc.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isEmpty()) {
            matrices.push();
            getContextModel().body.applyTransform(matrices);
            matrices.translate(0, 0, 0.02f);
            queue.submitModelPart(cape, matrices, RenderLayers.entitySolid(Rinozuxion.id("textures/white.png")),
                    light, OverlayTexture.DEFAULT_UV, null, Settings.color(capeColor), null);
            matrices.pop();
        }
        String hat = Settings.value("cos.hat", "None");
        ModelPart part = switch (hat) {
            case "Cap" -> cap;
            case "Top Hat" -> topHat;
            case "Crown" -> crown;
            default -> null;
        };
        if (part == null) return;
        matrices.push();
        getContextModel().head.applyTransform(matrices);
        queue.submitModelPart(part, matrices, RenderLayers.entitySolid(Rinozuxion.id("textures/white.png")),
                light, OverlayTexture.DEFAULT_UV, null, Settings.color(Settings.value("cos.color", "Red")), null);
        matrices.pop();
    }
}
