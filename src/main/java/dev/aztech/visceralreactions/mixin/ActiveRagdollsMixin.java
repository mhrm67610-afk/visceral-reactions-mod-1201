package dev.aztech.visceralreactions.mixin;

import dev.aztech.visceralreactions.reaction.ReactionState;
import dev.aztech.visceralreactions.reaction.ReactionTracker;
import dev.tomer.visceral.client.ActiveRagdolls;
import dev.tomer.visceral.client.data.RagdollProfile;
import dev.tomer.visceral.hit.HitInfo;
import dev.tomer.visceral.hit.PartHint;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ActiveRagdolls.class, remap = false)
public abstract class ActiveRagdollsMixin {

    @Inject(method = "hit", at = @At("RETURN"))
    private static void visceralReactions$onActiveHit(
            LivingEntity entity,
            RagdollProfile profile,
            HitInfo hit,
            double strength,
            double now,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())) return;

        ActiveRagdolls.Active active = ActiveRagdolls.get(entity);
        if (active == null) return;

        ReactionState state = ReactionTracker.getIfPresent(entity);
        if (state == null) return;

        if (hit != null && (hit.hint() == PartHint.HEAD || state.concussion >= 0.6f)) {
            Vector3d dir = hit.direction() != null
                    ? new Vector3d(hit.direction().x, hit.direction().y, hit.direction().z)
                    : new Vector3d(0, 0, 1);
            active.jolt(dir, Math.min(1.8, 0.7 + state.concussion));
        }
    }
}
