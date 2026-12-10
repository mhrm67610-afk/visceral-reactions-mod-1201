package dev.aztech.visceralreactions.client;

import dev.aztech.visceralreactions.reaction.ClutchSite;
import dev.aztech.visceralreactions.reaction.PostureMode;
import dev.aztech.visceralreactions.reaction.ReactionState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public final class ElbowKneePose {
    private ElbowKneePose() {}

    public static void updateJointBends(LivingEntity entity, ReactionState state, float limbSwing, float limbSwingAmount) {
        float targetLeftElbow = 0.12f;
        float targetRightElbow = 0.12f;
        float targetLeftKnee = 0.0f;
        float targetRightKnee = 0.0f;

        float swing = Mth.clamp(limbSwingAmount, 0.0f, 1.0f);
        if (swing > 0.05f) {
            float stride = Mth.sin(limbSwing * 0.6662f);
            targetLeftElbow += Math.max(0.0f, stride) * 0.35f * swing;
            targetRightElbow += Math.max(0.0f, -stride) * 0.35f * swing;
            targetLeftKnee = Math.max(0.0f, -stride) * 0.55f * swing;
            targetRightKnee = Math.max(0.0f, stride) * 0.55f * swing;
        }

        if (state != null) {
            if (state.clutchTicks > 0 && state.clutchSite != ClutchSite.NONE) {
                switch (state.clutchSite) {
                    case CHEST, STOMACH, PELVIS -> targetRightElbow = 1.45f;
                    case HEAD -> targetRightElbow = 1.85f;
                    case LEFT_ARM -> targetRightElbow = 1.35f;
                    case RIGHT_ARM -> targetLeftElbow = 1.35f;
                    default -> {}
                }
            }

            if (state.posture == PostureMode.COWERING || state.posture == PostureMode.GUARDING) {
                targetLeftElbow = Math.max(targetLeftElbow, 1.55f);
                targetRightElbow = Math.max(targetRightElbow, 1.25f);
            }

            if (state.posture == PostureMode.LIMPING) {
                targetRightKnee = Math.max(targetRightKnee, 0.65f);
            } else if (state.posture == PostureMode.CRAWLING) {
                targetLeftKnee = 1.25f;
                targetRightKnee = 1.25f;
                targetLeftElbow = Math.max(targetLeftElbow, 0.85f);
                targetRightElbow = Math.max(targetRightElbow, 0.85f);
            }

            state.leftElbowBend = Mth.lerp(0.28f, state.leftElbowBend, targetLeftElbow);
            state.rightElbowBend = Mth.lerp(0.28f, state.rightElbowBend, targetRightElbow);
            state.leftKneeBend = Mth.lerp(0.28f, state.leftKneeBend, targetLeftKnee);
            state.rightKneeBend = Mth.lerp(0.28f, state.rightKneeBend, targetRightKnee);
        }
    }
}
