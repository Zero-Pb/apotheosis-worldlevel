package dev.moka.apothicworldtiers.capability;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ApothicWorldTiers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TierCapability {

    public static final Capability<TierData> TIER_DATA =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private static final ResourceLocation ID =
            new ResourceLocation(ApothicWorldTiers.MOD_ID, "tier_data");

    private TierCapability() {
    }

    public static LazyOptional<TierData> get(Player player) {
        return player.getCapability(TIER_DATA);
    }

    /** Convenience accessor; returns a throwaway default if the capability is missing. */
    public static TierData getOrDefault(Player player) {
        return get(player).orElseGet(TierData::new);
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(ID, new Provider());
        }
    }

    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final TierData data = new TierData();
        private final LazyOptional<TierData> optional = LazyOptional.of(() -> data);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return TIER_DATA.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return data.save();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            data.load(tag);
        }
    }
}
