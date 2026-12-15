package dev.moka.apothicworldtiers;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.moka.apothicworldtiers.capability.TierData;
import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.network.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Apothic World Tiers: an unofficial backport of the Apotheosis 8.x World Tier
 * system to Apotheosis 7.x on Minecraft 1.20.1 (Forge).
 */
@Mod(ApothicWorldTiers.MOD_ID)
public class ApothicWorldTiers {

    public static final String MOD_ID = "apothic_world_tiers";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ApothicWorldTiers() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, TierConfig.SPEC);

        modBus.addListener(this::commonSetup);
        modBus.addListener((net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent event) ->
                event.register(TierData.class));

        // All other event handlers are annotation-driven (@Mod.EventBusSubscriber).
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
