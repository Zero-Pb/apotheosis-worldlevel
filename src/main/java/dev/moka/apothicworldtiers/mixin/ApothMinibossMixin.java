package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import dev.shadowsoffire.apotheosis.adventure.boss.ApothMiniboss;

/** Pushes the relevant player's world tier around Apotheosis loot generation. */
@Mixin(ApothMiniboss.class)
public abstract class ApothMinibossMixin {

    @Inject(method = "transformMiniboss", remap = false, at = @At("HEAD"))
    private void awt$pushTier(ServerLevelAccessor level, Mob mob, RandomSource random, float luck, CallbackInfo ci) {
        LootTierContext.pushNear(mob.level(), mob);
    }

    @Inject(method = "transformMiniboss", remap = false, at = @At("RETURN"))
    private void awt$popTier(ServerLevelAccessor level, Mob mob, RandomSource random, float luck, CallbackInfo ci) {
        LootTierContext.pop();
    }
}
