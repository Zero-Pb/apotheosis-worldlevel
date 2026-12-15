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

/**
 * Pushes the nearest player's world tier around wandering-trader affix trades.
 *
 * <p>{@code AffixTrade.getOffer} implements the vanilla
 * {@code VillagerTrades.ItemListing} interface (via Apotheosis' {@code JsonTrade}),
 * so in production it carries the SRG name {@code m_213663_}. The Mixin annotation
 * processor cannot resolve the obfuscation mapping through the intermediate
 * {@code JsonTrade} interface, so both names are listed explicitly with
 * {@code remap = false}. Only one of the two exists in any given environment
 * (Mojang name in dev, SRG name in production), hence {@code require = 1}.
 */
@Mixin(AffixTrade.class)
public abstract class AffixTradeMixin {

    @Inject(method = {
        "getOffer(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/trading/MerchantOffer;",
        "m_213663_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/trading/MerchantOffer;"
    }, at = @At("HEAD"), remap = false, require = 1)
    private void awt$pushTier(Entity trader, RandomSource rand,
                              CallbackInfoReturnable<MerchantOffer> cir) {
        LootTierContext.pushNear(trader.level(), trader);
    }

    @Inject(method = {
        "getOffer(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/trading/MerchantOffer;",
        "m_213663_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/trading/MerchantOffer;"
    }, at = @At("RETURN"), remap = false, require = 1)
    private void awt$popTier(Entity trader, RandomSource rand,
                             CallbackInfoReturnable<MerchantOffer> cir) {
        LootTierContext.pop();
    }
}
