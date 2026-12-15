package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import dev.shadowsoffire.apotheosis.adventure.affix.trades.AffixTrade;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;

/** Pushes the nearest player's world tier around wandering-trader affix trades. */
@Mixin(AffixTrade.class)
public abstract class AffixTradeMixin {

    @Inject(method = "getOffer", at = @At("HEAD"))
    private void awt$pushTier(Entity trader, RandomSource rand,
                              CallbackInfoReturnable<MerchantOffer> cir) {
        LootTierContext.pushNear(trader.level(), trader);
    }

    @Inject(method = "getOffer", at = @At("RETURN"))
    private void awt$popTier(Entity trader, RandomSource rand,
                             CallbackInfoReturnable<MerchantOffer> cir) {
        LootTierContext.pop();
    }
}
