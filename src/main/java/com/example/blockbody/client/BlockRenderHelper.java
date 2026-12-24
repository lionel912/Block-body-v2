package com.example.blockbody.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockRenderHelper {
    private BlockRenderHelper() {
    }

    /**
     * Menggambar satu blok sebagai balok yang menempel pada bagian model.
     * x, y, z = sudut awal; w, h, d = ukuran (satuan piksel model, 16 = 1 blok).
     */
    public static void draw(BlockState state, ModelPart modelPart, PoseStack poseStack,
                            MultiBufferSource buffer, int light, int overlay,
                            float x, float y, float z, float w, float h, float d) {
        if (state.isAir()) {
            return;
        }
        poseStack.pushPose();
        modelPart.translateAndRotate(poseStack);
        // Model entity terbalik pada sumbu X dan Y, jadi blok diputar balik di sini.
        poseStack.translate((x + w) / 16.0F, (y + h) / 16.0F, z / 16.0F);
        poseStack.scale(-w / 16.0F, -h / 16.0F, d / 16.0F);
        Minecraft.getInstance().getBlockRenderer()
                .renderSingleBlock(state, poseStack, buffer, light, overlay);
        poseStack.popPose();
    }
}
