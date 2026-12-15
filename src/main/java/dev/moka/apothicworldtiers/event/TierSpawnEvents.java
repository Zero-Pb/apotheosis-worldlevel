package dev.moka.apothicworldtiers.event;

import java.util.HashMap;
import java.util.Map;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.tier.AffixRarity;
import dev.moka.apothicworldtiers.tier.TierManager;
import dev.moka.apothicworldtiers.tier.WorldTier;
import dev.shadowsoffire.apotheosis.adventure.boss.ApothBoss;
import dev.shadowsoffire.apotheosis.adventure.boss.BossRegistry;
import dev.shadowsoffire.apotheosis.adventure.compat.GameStagesCompat.IStaged;
import dev.shadowsoffire.apotheosis.adventure.loot.LootCategory;
import dev.shadowsoffire.apotheosis.adventure.loot.LootController;
import dev.shadowsoffire.placebo.reload.WeightedDynamicRegistry.IDimensional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tier-driven spawn extras, layered on top of Apotheosis' own systems:
 * extra boss ("invader") spawns from Frontier upwards, and an extra chance
 * for naturally spawned hostiles to wear a guaranteed-drop affix item.
 * Both use the nearest player's tier and are fully configurable (0 disables).
 */
@Mod.EventBusSubscriber(modid = ApothicWorldTiers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TierSpawnEvents {

    private static final Map<ResourceLocation, Long> BOSS_COOLDOWN_UNTIL = new HashMap<>();

    private TierSpawnEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void extraBosses(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL
                || event.getLevel().isClientSide()
                || event.getResult() == Event.Result.DENY
                || !(event.getEntity() instanceof Monster)) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        Player player = level.getNearestPlayer(event.getX(), event.getY(), event.getZ(), 128, false);
        if (player == null) {
            return;
        }
        WorldTier tier = TierManager.currentTier(player);
        double chance = TierConfig.bossSpawnChance(tier);
        if (chance <= 0.0) {
            return;
        }
        ResourceLocation dimension = level.dimension().location();
        long now = level.getGameTime();
        if (now < BOSS_COOLDOWN_UNTIL.getOrDefault(dimension, 0L)) {
            return;
        }
        RandomSource rand = level.getRandom();
        if (rand.nextDouble() > chance) {
            return;
        }
        ApothBoss bossDef = BossRegistry.INSTANCE.getRandomItem(rand, player.getLuck(),
                IDimensional.matches(level), IStaged.matches(player));
        if (bossDef == null) {
            return;
        }
        Mob boss = bossDef.createBoss(event.getLevel(),
                BlockPos.containing(event.getX() - 0.5, event.getY(), event.getZ() - 0.5),
                rand, player.getLuck());
        if (!player.isCreative()) {
            boss.setTarget(player);
        }
        if (level.addFreshEntityWithPassengers(boss)) {
            event.setResult(Event.Result.DENY);
            BOSS_COOLDOWN_UNTIL.put(dimension,
                    now + TierConfig.BOSS_SPAWN_COOLDOWN.get());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void extraAffixEquipment(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL
                || event.getLevel().isClientSide()
                || event.getResult() == Event.Result.DENY
                || !(event.getEntity() instanceof Monster mob)) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        Player player = level.getNearestPlayer(event.getX(), event.getY(), event.getZ(), 128, false);
        if (player == null) {
            return;
        }
        double chance = TierConfig.affixEquipChance(TierManager.currentTier(player));
        if (chance <= 0.0 || level.getRandom().nextDouble() > chance) {
            return;
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (AffixRarity.of(mob.getItemBySlot(slot)) != null) {
                return; // Apotheosis already equipped this mob.
            }
        }
        ItemStack affixItem = LootController.createRandomLootItem(
                level.getRandom(), null, player, level);
        if (affixItem.isEmpty()) {
            return;
        }
        LootCategory category = LootCategory.forItem(affixItem);
        if (category.isNone() || category.getSlots().length == 0) {
            return;
        }
        EquipmentSlot slot = category.getSlots()[0];
        if (!mob.getItemBySlot(slot).isEmpty()) {
            return;
        }
        mob.setItemSlot(slot, affixItem);
        mob.setGuaranteedDrop(slot);
    }
}
