package dev.aztech.visceralreactions.mixin;

import dev.aztech.visceralreactions.client.ElbowKneePose;
import dev.aztech.visceralreactions.reaction.ReactionState;
import dev.aztech.visceralreactions.reaction.ReactionTracker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void visceralReactions$updateElbowsAndKnees(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        ReactionState state = ReactionTracker.getIfPresent(entity);
        if (state == null) return;

        ElbowKneePose.updateJointBends(entity, state, limbSwing, limbSwingAmount);

        HumanoidModel<?> self = (HumanoidModel<?>) (Object) this;
        self.rightArm.visible = state.rightElbowBend <= 0.18f;
        self.leftArm.visible = state.leftElbowBend <= 0.18f;
        self.rightLeg.visible = state.rightKneeBend <= 0.18f;
        self.leftLeg.visible = state.leftKneeBend <= 0.18f;
    }
}
