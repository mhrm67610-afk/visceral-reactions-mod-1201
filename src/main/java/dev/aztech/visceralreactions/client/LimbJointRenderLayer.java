package dev.aztech.visceralreactions.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.aztech.visceralreactions.reaction.ReactionState;
import dev.aztech.visceralreactions.reaction.ReactionTracker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class LimbJointRenderLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public LimbJointRenderLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        ReactionState state = ReactionTracker.getIfPresent(entity);
        if (state == null) return;

        M model = this.getParentModel();
        ResourceLocation texture = this.getTextureLocation(entity);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0f);

        if (state.rightElbowBend > 0.18f) {
            renderBentLimb(poseStack, consumer, packedLight, overlay, model.rightArm, -state.rightElbowBend);
        }
        if (state.leftElbowBend > 0.18f) {
            renderBentLimb(poseStack, consumer, packedLight, overlay, model.leftArm, -state.leftElbowBend);
        }
        if (state.rightKneeBend > 0.18f) {
            renderBentLimb(poseStack, consumer, packedLight, overlay, model.rightLeg, state.rightKneeBend);
        }
        if (state.leftKneeBend > 0.18f) {
            renderBentLimb(poseStack, consumer, packedLight, overlay, model.leftLeg, state.leftKneeBend);
        }
    }

    private static void renderBentLimb(
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int overlay,
            ModelPart part,
            float jointBendRad
    ) {
        boolean prevVisible = part.visible;
        part.visible = true;

        poseStack.pushPose();
        part.translateAndRotate(poseStack);
        poseStack.scale(1.0f, 0.52f, 1.0f);
        part.render(poseStack, consumer, packedLight, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
        poseStack.popPose();

        poseStack.pushPose();
        part.translateAndRotate(poseStack);
        poseStack.translate(0.0f, 0.375f, 0.0f);
        poseStack.mulPose(Axis.XP.rotation(jointBendRad));
        poseStack.scale(0.98f, 0.52f, 0.98f);
        part.render(poseStack, consumer, packedLight, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
        poseStack.popPose();

        part.visible = prevVisible;
    }
}
