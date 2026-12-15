package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import dev.shadowsoffire.apotheosis.adventure.loot.LootController;

/** Pushes the relevant player's world tier around Apotheosis loot generation. */
@Mixin(LootController.class)
public abstract class LootControllerMixin {

    @Inject(method = "createRandomLootItem", remap = false, at = @At("HEAD"))
    private static void awt$pushTier(RandomSource rand, LootRarity rarity, Player player, ServerLevelAccessor level, CallbackInfoReturnable<ItemStack> cir) {
        LootTierContext.pushPlayer(player);
    }

    @Inject(method = "createRandomLootItem", remap = false, at = @At("RETURN"))
    private static void awt$popTier(RandomSource rand, LootRarity rarity, Player player, ServerLevelAccessor level, CallbackInfoReturnable<ItemStack> cir) {
        LootTierContext.pop();
    }
}
