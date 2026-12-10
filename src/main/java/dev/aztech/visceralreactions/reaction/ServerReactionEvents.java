package dev.aztech.visceralreactions.reaction;

import dev.aztech.visceralreactions.net.ReactionNetwork;
import dev.aztech.visceralreactions.net.SyncReactionPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

public class ServerReactionEvents {
    private static final UUID LIMP_SPEED_MOD_ID = UUID.fromString("9f4a8d2c-7e1b-4c5a-9b3d-2a1e4f6c8d01");

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        ClutchSite site = inferHitSite(entity, event.getSource());
        ReactionState state = ReactionTracker.get(entity);
        state.onHit(site, event.getAmount(), entity.getMaxHealth());

        ReactionNetwork.syncToTracking(entity, new SyncReactionPacket(entity.getId(), state.save()));
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        ReactionState state = ReactionTracker.getIfPresent(entity);
        if (state == null) return;

        state.tickDecay(entity.getHealth() / Math.max(1.0f, entity.getMaxHealth()));
        applySpeedPenalty(entity, state);

        if (entity.tickCount % 10 == 0) {
            ReactionNetwork.syncToTracking(entity, new SyncReactionPacket(entity.getId(), state.save()));
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        ReactionTracker.remove(event.getEntity());
    }

    private static void applySpeedPenalty(LivingEntity entity, ReactionState state) {
        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        speed.removeModifier(LIMP_SPEED_MOD_ID);
        double penalty = 0.0;
        if (state.posture == PostureMode.CRAWLING) {
            penalty = -0.55;
        } else if (state.posture == PostureMode.LIMPING) {
            penalty = -0.32;
        } else if (state.posture == PostureMode.COWERING) {
            penalty = -0.22;
        }
        if (penalty < 0.0) {
            speed.addTransientModifier(new AttributeModifier(
                    LIMP_SPEED_MOD_ID,
                    "Visceral injury limp",
                    penalty,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            ));
        }
    }

    private static ClutchSite inferHitSite(LivingEntity target, DamageSource source) {
        Vec3 pos = source.getSourcePosition();
        if (pos == null) {
            return ClutchSite.CHEST;
        }
        double relY = (pos.y - target.getY()) / Math.max(0.5, target.getBbHeight());
        if (relY >= 0.72) return ClutchSite.HEAD;
        if (relY >= 0.48) return ClutchSite.CHEST;
        if (relY >= 0.30) return ClutchSite.STOMACH;
        return ClutchSite.PELVIS;
    }
}
