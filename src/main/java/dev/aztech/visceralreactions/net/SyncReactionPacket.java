package dev.aztech.visceralreactions.net;

import dev.aztech.visceralreactions.reaction.ReactionState;
import dev.aztech.visceralreactions.reaction.ReactionTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncReactionPacket {
    private final int entityId;
    private final CompoundTag stateTag;

    public SyncReactionPacket(int entityId, CompoundTag stateTag) {
        this.entityId = entityId;
        this.stateTag = stateTag;
    }

    public static void encode(SyncReactionPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeNbt(msg.stateTag);
    }

    public static SyncReactionPacket decode(FriendlyByteBuf buf) {
        int id = buf.readVarInt();
        CompoundTag tag = buf.readNbt();
        return new SyncReactionPacket(id, tag == null ? new CompoundTag() : tag);
    }

    public static void handle(SyncReactionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Entity e = mc.level.getEntity(msg.entityId);
            if (e instanceof LivingEntity living) {
                ReactionState state = ReactionTracker.get(living);
                state.load(msg.stateTag);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
