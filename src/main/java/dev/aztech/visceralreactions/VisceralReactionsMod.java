package dev.aztech.visceralreactions;

import dev.aztech.visceralreactions.net.ReactionNetwork;
import dev.aztech.visceralreactions.reaction.ServerReactionEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(VisceralReactionsMod.MOD_ID)
public class VisceralReactionsMod {
    public static final String MOD_ID = "visceral_reactions";

    public VisceralReactionsMod() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onCommonSetup);
        MinecraftForge.EVENT_BUS.register(new ServerReactionEvents());
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ReactionNetwork::register);
    }
}
