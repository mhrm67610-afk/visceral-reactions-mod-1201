package dev.aztech.visceralreactions.mixin;

import dev.aztech.visceralreactions.reaction.ClutchSite;
import dev.aztech.visceralreactions.reaction.PostureMode;
import dev.aztech.visceralreactions.reaction.ReactionState;
import dev.aztech.visceralreactions.reaction.ReactionTracker;
import dev.tomer.visceral.client.HitReactions;
import dev.tomer.visceral.client.skeleton.PoseModel;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = HitReactions.class, remap = false)
public abstract class HitReactionsMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private static void visceralReactions$applyInjuryPostures(
            LivingEntity entity,
            PoseModel model,
            Matrix4f rootTransform,
            CallbackInfo ci
    ) {
        ReactionState state = ReactionTracker.getIfPresent(entity);
        if (state == null || (state.pain <= 0.02f && state.clutchTicks <= 0 && state.posture == PostureMode.NORMAL)) {
            return;
        }

        Object head = findPart(model, "head");
        Object torso = findPart(model, "body", "torso", "chest");
        Object rightArm = findPart(model, "right_arm", "rightArm", "arm_right");
        Object leftArm = findPart(model, "left_arm", "leftArm", "arm_left");

        float time = entity.tickCount + (entity.level().isClientSide() ? 0.5f : 0.0f);

        if (head != null && (state.concussion > 0.15f || state.shock > 0.3f)) {
            float droop = Math.min(0.65f, state.concussion * 0.5f + state.shock * 0.25f);
            float tremor = (float) Math.sin(time * 1.9f) * 0.04f * state.pain;
            rotateLocal(model, head, droop, tremor, 0.0f);
        }

        if (torso != null && (state.posture == PostureMode.COWERING || state.clutchSite == ClutchSite.STOMACH || state.clutchSite == ClutchSite.CHEST)) {
            float hunch = state.posture == PostureMode.COWERING ? 0.42f : 0.24f;
            rotateLocal(model, torso, hunch, 0.0f, 0.0f);
        }

        if (state.clutchTicks > 0 && state.clutchSite != ClutchSite.NONE) {
            switch (state.clutchSite) {
                case CHEST, STOMACH, PELVIS -> {
                    if (rightArm != null) rotateLocal(model, rightArm, -0.55f, 0.45f, -0.25f);
                }
                case HEAD -> {
                    if (rightArm != null) rotateLocal(model, rightArm, -1.25f, 0.35f, -0.2f);
                }
                case LEFT_ARM -> {
                    if (rightArm != null) rotateLocal(model, rightArm, -0.5f, 0.65f, -0.15f);
                }
                case RIGHT_ARM -> {
                    if (leftArm != null) rotateLocal(model, leftArm, -0.5f, -0.65f, 0.15f);
                }
                default -> {}
            }
        }

        if (state.posture == PostureMode.COWERING || state.posture == PostureMode.GUARDING) {
            if (leftArm != null) {
                rotateLocal(model, leftArm, -1.05f, -0.35f, 0.2f);
            }
        }
    }

    private static Object findPart(PoseModel model, String... candidates) {
        if (model == null || model.names == null) return null;
        for (Map.Entry<Object, String> entry : model.names.entrySet()) {
            String name = entry.getValue();
            if (name == null) continue;
            String lower = name.toLowerCase();
            for (String c : candidates) {
                if (lower.equals(c.toLowerCase()) || lower.contains(c.toLowerCase())) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }

    private static void rotateLocal(PoseModel model, Object part, float rx, float ry, float rz) {
        Matrix4f mat = model.localMatrix(part, new Matrix4f());
        Vector3f pivot = model.pivot(part, new Vector3f());
        mat.translate(pivot);
        mat.rotateXYZ(rx, ry, rz);
        mat.translate(-pivot.x, -pivot.y, -pivot.z);
        model.writeLocal(part, mat);
    }
}
