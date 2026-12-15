package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.moka.apothicworldtiers.loot.LootTierContext;
import net.minecraft.world.level.storage.loot.LootContext;
import dev.shadowsoffire.apotheosis.adventure.loot.GemLootPoolEntry;

/** Pushes the relevant player's world tier around Apotheosis loot generation. */
@Mixin(GemLootPoolEntry.class)
public abstract class GemLootPoolEntryMixin {

    @Inject(method = "createItemStack(Ljava/util/function/Consumer;Lnet/minecraft/world/level/storage/loot/LootContext;)V", at = @At("HEAD"))
    private void awt$pushTier(java.util.function.Consumer<net.minecraft.world.item.ItemStack> list, LootContext ctx, CallbackInfo ci) {
        LootTierContext.pushContext(ctx);
    }

    @Inject(method = "createItemStack(Ljava/util/function/Consumer;Lnet/minecraft/world/level/storage/loot/LootContext;)V", at = @At("RETURN"))
    private void awt$popTier(java.util.function.Consumer<net.minecraft.world.item.ItemStack> list, LootContext ctx, CallbackInfo ci) {
        LootTierContext.pop();
    }
}
