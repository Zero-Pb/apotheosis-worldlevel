package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import dev.shadowsoffire.apotheosis.adventure.AdventureEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

/** Pushes the killer's world tier around Apotheosis' mob gem drops. */
@Mixin(AdventureEvents.class)
public abstract class AdventureEventsMixin {

    @Inject(method = "dropsHigh", remap = false, at = @At("HEAD"))
    private void awt$pushTier(LivingDropsEvent event, CallbackInfo ci) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LootTierContext.pushPlayer(player);
        } else {
            LootTierContext.pushNear(event.getEntity().level(), event.getEntity());
        }
    }

    @Inject(method = "dropsHigh", remap = false, at = @At("RETURN"))
    private void awt$popTier(LivingDropsEvent event, CallbackInfo ci) {
        LootTierContext.pop();
    }
}
