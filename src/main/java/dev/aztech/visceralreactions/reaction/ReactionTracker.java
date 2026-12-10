package dev.aztech.visceralreactions.reaction;

import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ReactionTracker {
    private static final Map<UUID, ReactionState> STATES = new ConcurrentHashMap<>();

    private ReactionTracker() {}

    public static ReactionState get(LivingEntity entity) {
        return STATES.computeIfAbsent(entity.getUUID(), id -> new ReactionState());
    }

    public static ReactionState getIfPresent(LivingEntity entity) {
        return STATES.get(entity.getUUID());
    }

    public static void remove(LivingEntity entity) {
        STATES.remove(entity.getUUID());
    }
}
