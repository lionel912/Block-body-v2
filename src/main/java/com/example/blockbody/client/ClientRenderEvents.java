package com.example.blockbody.client;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = BlockBody.MODID, value = Dist.CLIENT)
public final class ClientRenderEvents {
    private ClientRenderEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeRender(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof AbstractClientPlayer player
                && !player.isInvisible() && !player.isSpectator()
                && event.getRenderer().getModel() instanceof PlayerModel<?> model) {
            hideBlockParts(model, player.getData(ModAttachments.BODY));
        }
    }

    @SubscribeEvent
    public static void afterRender(RenderLivingEvent.Post<?, ?> event) {
        if (event.getEntity() instanceof AbstractClientPlayer player
                && !player.isInvisible() && !player.isSpectator()
                && event.getRenderer().getModel() instanceof PlayerModel<?> model) {
            setVisible(model, true);
        }
    }

    /** Tangan pada sudut pandang orang pertama. */
    @SubscribeEvent
    public static void renderArm(RenderArmEvent event) {
        AbstractClientPlayer player = event.getPlayer();
        EntityRenderer<? super AbstractClientPlayer> renderer =
                Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        if (!(renderer instanceof PlayerRenderer playerRenderer)) {
            return;
        }

        PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();
        // Reset pose seperti yang dilakukan Minecraft sebelum menggambar tangan.
        model.attackTime = 0.0F;
        model.crouching = false;
        model.swimAmount = 0.0F;
        // Cegah pose sisa (misalnya memanah) dari pemain yang terakhir digambar.
        model.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        model.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        model.setupAnim(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

        boolean right = event.getArm() == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        arm.xRot = 0.0F;

        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        float width = slim ? 3 : 4;
        float x = right ? (slim ? -2 : -3) : -1;

        BodyPart part = right ? BodyPart.RIGHT_ARM : BodyPart.LEFT_ARM;
        BlockState state = player.getData(ModAttachments.BODY).state(part);
        if (state.isAir()) {
            return; // bagian normal: biarkan Minecraft menggambar tangan asli
        }
        BlockRenderHelper.draw(state, arm,
                event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                OverlayTexture.NO_OVERLAY, x, -2, -2, width, 12, 4);
        event.setCanceled(true);
    }

    private static void hideBlockParts(PlayerModel<?> model, BodyData data) {
        if (!data.state(BodyPart.HEAD).isAir()) {
            model.head.visible = false;
            model.hat.visible = false;
        }
        if (!data.state(BodyPart.BODY).isAir()) {
            model.body.visible = false;
            model.jacket.visible = false;
        }
        if (!data.state(BodyPart.RIGHT_ARM).isAir()) {
            model.rightArm.visible = false;
            model.rightSleeve.visible = false;
        }
        if (!data.state(BodyPart.LEFT_ARM).isAir()) {
            model.leftArm.visible = false;
            model.leftSleeve.visible = false;
        }
        if (!data.state(BodyPart.RIGHT_LEG).isAir()) {
            model.rightLeg.visible = false;
            model.rightPants.visible = false;
        }
        if (!data.state(BodyPart.LEFT_LEG).isAir()) {
            model.leftLeg.visible = false;
            model.leftPants.visible = false;
        }
    }

    private static void setVisible(PlayerModel<?> model, boolean visible) {
        model.head.visible = visible;
        model.hat.visible = visible;
        model.body.visible = visible;
        model.jacket.visible = visible;
        model.rightArm.visible = visible;
        model.rightSleeve.visible = visible;
        model.leftArm.visible = visible;
        model.leftSleeve.visible = visible;
        model.rightLeg.visible = visible;
        model.rightPants.visible = visible;
        model.leftLeg.visible = visible;
        model.leftPants.visible = visible;
    }
}
