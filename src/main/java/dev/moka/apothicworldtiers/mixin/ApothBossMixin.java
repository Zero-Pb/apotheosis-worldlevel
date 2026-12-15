package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import dev.shadowsoffire.apotheosis.adventure.boss.ApothBoss;

/** Pushes the relevant player's world tier around Apotheosis loot generation. */
@Mixin(ApothBoss.class)
public abstract class ApothBossMixin {

    @Inject(method = "initBoss", remap = false, at = @At("HEAD"))
    private void awt$pushTier(RandomSource rand, Mob entity, float luck, LootRarity rarity, CallbackInfo ci) {
        LootTierContext.pushNear(entity.level(), entity);
    }

    @Inject(method = "initBoss", remap = false, at = @At("RETURN"))
    private void awt$popTier(RandomSource rand, Mob entity, float luck, LootRarity rarity, CallbackInfo ci) {
        LootTierContext.pop();
    }
}
