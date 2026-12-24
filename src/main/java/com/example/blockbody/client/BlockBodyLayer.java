package com.example.blockbody.client;

import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;

public class BlockBodyLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public BlockBodyLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || player.isSpectator()) {
            return;
        }

        PlayerModel<AbstractClientPlayer> model = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        float armWidth = slim ? 3 : 4;
        float rightArmX = slim ? -2 : -3;

        BodyData data = player.getData(ModAttachments.BODY);

        BlockRenderHelper.draw(data.state(BodyPart.HEAD), model.head, pose, buffer, light, overlay,
                -4, -8, -4, 8, 8, 8);
        BlockRenderHelper.draw(data.state(BodyPart.BODY), model.body, pose, buffer, light, overlay,
                -4, 0, -2, 8, 12, 4);
        BlockRenderHelper.draw(data.state(BodyPart.RIGHT_ARM), model.rightArm, pose, buffer, light, overlay,
                rightArmX, -2, -2, armWidth, 12, 4);
        BlockRenderHelper.draw(data.state(BodyPart.LEFT_ARM), model.leftArm, pose, buffer, light, overlay,
                -1, -2, -2, armWidth, 12, 4);
        BlockRenderHelper.draw(data.state(BodyPart.RIGHT_LEG), model.rightLeg, pose, buffer, light, overlay,
                -2, 0, -2, 4, 12, 4);
        BlockRenderHelper.draw(data.state(BodyPart.LEFT_LEG), model.leftLeg, pose, buffer, light, overlay,
                -2, 0, -2, 4, 12, 4);
    }
}
