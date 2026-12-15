package dev.moka.apothicworldtiers.event;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import dev.moka.apothicworldtiers.capability.TierCapability;
import dev.moka.apothicworldtiers.capability.TierData;
import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.tier.TierManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ApothicWorldTiers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerTierEvents {

    private PlayerTierEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TierManager.applyPlayerBonuses(player);
            TierManager.evaluateUnlocks(player);
            TierManager.sync(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TierManager.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TierManager.applyPlayerBonuses(player);
            TierManager.sync(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player clone = event.getEntity();
        // The original's capabilities are invalidated on death; revive them to copy.
        original.reviveCaps();
        TierCapability.get(original).ifPresent(oldData ->
                TierCapability.get(clone).ifPresent(newData -> newData.copyFrom(oldData)));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        // Equipment changes have no single reliable event; poll once a second.
        if (player.tickCount % 20 == 0) {
            TierManager.evaluateUnlocks(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof ServerPlayer player)) {
            return;
        }
        Entity victim = event.getEntity();
        TierData data = TierCapability.getOrDefault(player);
        boolean changed = false;
        if (victim instanceof WitherBoss && !data.killedWither()) {
            data.setKilledWither(true);
            changed = true;
        }
        if (victim instanceof EnderDragon && !data.killedDragon()) {
            data.setKilledDragon(true);
            changed = true;
        }
        if (isApotheosisBoss(victim) && !data.killedApothBoss()) {
            data.setKilledApothBoss(true);
            changed = true;
        }
        if (changed) {
            TierManager.evaluateUnlocks(player);
            TierManager.sync(player);
        }
    }

    /**
     * Apotheosis marks its bosses in persistent data ({@code apoth.boss});
     * the boss may be riding a mount, so passengers are checked too.
     * Verified against the Apotheosis 1.20 branch source (ApothBoss#initBoss).
     */
    static boolean isApotheosisBoss(Entity entity) {
        return entity.getSelfAndPassengers()
                .anyMatch(e -> e.getPersistentData().getBoolean("apoth.boss"));
    }

    @SubscribeEvent
    public static void onXpChange(PlayerXpEvent.XpChange event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || event.getAmount() <= 0) {
            return;
        }
        double mult = TierConfig.xpMult(TierManager.currentTier(player));
        if (mult != 1.0) {
            event.setAmount(Math.max(1, (int) Math.round(event.getAmount() * mult)));
        }
    }
}
