package dev.aztech.visceralreactions.net;

import dev.aztech.visceralreactions.VisceralReactionsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ReactionNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(VisceralReactionsMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int nextId = 0;

    private ReactionNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(
                nextId++,
                SyncReactionPacket.class,
                SyncReactionPacket::encode,
                SyncReactionPacket::decode,
                SyncReactionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void syncToTracking(LivingEntity entity, SyncReactionPacket packet) {
        if (!entity.level().isClientSide()) {
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
        }
    }
}
