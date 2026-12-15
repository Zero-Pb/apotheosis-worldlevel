package dev.moka.apothicworldtiers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.tier.TierManager;
import dev.moka.apothicworldtiers.tier.WorldTier;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu.TableStats;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Caps enchanting table Eterna by the world tier of the nearest player
 * (the player using the table), mirroring the 1.21+ tier Eterna limits
 * (level caps 30/45/60/75/100, i.e. 15/22.5/30/37.5/50 Eterna in 7.x).
 */
@Mixin(ApothEnchantmentMenu.class)
public abstract class ApothEnchantmentMenuMixin {

    @Inject(method = "gatherStats(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;I)"
            + "Ldev/shadowsoffire/apotheosis/ench/table/ApothEnchantmentMenu$TableStats;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private static void awt$capEterna(Level level, BlockPos pos, int itemEnch,
                                      CallbackInfoReturnable<TableStats> cir) {
        if (level.isClientSide || !TierConfig.ENCHANTING_CAP.get()) {
            return;
        }
        TableStats stats = cir.getReturnValue();
        if (stats == null) {
            return;
        }
        WorldTier tier = TierManager.nearestPlayerTier(level,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16);
        double cap = TierConfig.maxEterna(tier);
        if (stats.eterna() > cap) {
            cir.setReturnValue(new TableStats((float) cap, stats.quanta(), stats.arcana(),
                    stats.rectification(), stats.clues(), stats.blacklist(), stats.treasure()));
        }
    }
}
