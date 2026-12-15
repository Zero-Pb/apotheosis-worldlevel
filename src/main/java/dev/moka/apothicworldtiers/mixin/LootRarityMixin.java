package dev.moka.apothicworldtiers.mixin;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.moka.apothicworldtiers.loot.TierLootRoller;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import dev.shadowsoffire.apotheosis.adventure.loot.RarityClamp;
import net.minecraft.util.RandomSource;

/**
 * Replaces Apotheosis' rarity roll with a tier-biased roll when a loot tier
 * context is active (see LootTierContext). Outside a context, the original
 * roll runs unchanged.
 */
@Mixin(LootRarity.class)
public abstract class LootRarityMixin {

    @Inject(method = "random(Lnet/minecraft/util/RandomSource;FLdev/shadowsoffire/apotheosis/adventure/loot/RarityClamp;)"
            + "Ldev/shadowsoffire/apotheosis/adventure/loot/LootRarity;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void awt$tierBiasedRoll(RandomSource rand, float luck,
                                           @Nullable RarityClamp clamp,
                                           CallbackInfoReturnable<LootRarity> cir) {
        LootRarity rolled = TierLootRoller.roll(rand, luck, clamp);
        if (rolled != null) {
            cir.setReturnValue(rolled);
        }
    }
}
