package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import net.minecraft.world.level.storage.loot.LootContext;
import dev.shadowsoffire.apotheosis.adventure.loot.AffixConvertLootModifier;

/** Pushes the relevant player's world tier around Apotheosis loot generation. */
@Mixin(AffixConvertLootModifier.class)
public abstract class AffixConvertLootModifierMixin {

    @Inject(method = "doApply", remap = false, at = @At("HEAD"))
    private void awt$pushTier(it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack> generatedLoot, LootContext context, CallbackInfoReturnable<it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack>> cir) {
        LootTierContext.pushContext(context);
    }

    @Inject(method = "doApply", remap = false, at = @At("RETURN"))
    private void awt$popTier(it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack> generatedLoot, LootContext context, CallbackInfoReturnable<it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack>> cir) {
        LootTierContext.pop();
    }
}
