package dev.moka.apothicworldtiers.client;

import org.lwjgl.glfw.GLFW;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ApothicWorldTiers.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {

    public static final KeyMapping OPEN_TIER_SCREEN = new KeyMapping(
            "key.apothic_world_tiers.open_tier_screen",
            KeyConflictContext.IN_GAME,
            KeyModifier.CONTROL,
            com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_T,
            "key.categories.apothic_world_tiers");

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_TIER_SCREEN);
    }
}

