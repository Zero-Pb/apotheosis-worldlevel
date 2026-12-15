package dev.moka.apothicworldtiers.tier;

import java.util.UUID;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import dev.moka.apothicworldtiers.capability.TierCapability;
import dev.moka.apothicworldtiers.capability.TierData;
import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.network.ModNetwork;
import dev.moka.apothicworldtiers.network.SyncTierPacket;
import net.minecraft.advancements.Advancement;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Server-side tier logic: unlock evaluation, activation, sync, player bonuses. */
public final class TierManager {

    private static final UUID LUCK_MODIFIER_ID =
            UUID.fromString("a7c2e1b4-3d5f-4a6b-9c8d-1e2f3a4b5c6d");

    private TierManager() {
    }

    public static WorldTier currentTier(Player player) {
        return TierCapability.getOrDefault(player).current();
    }

    /** Tier of the nearest player to a position, or Haven when nobody is in range. */
    public static WorldTier nearestPlayerTier(net.minecraft.world.level.Level level,
                                              double x, double y, double z, double radius) {
        Player nearest = level.getNearestPlayer(x, y, z, radius, false);
        return nearest == null ? WorldTier.HAVEN : currentTier(nearest);
    }

    public static void sync(ServerPlayer player) {
        TierData data = TierCapability.getOrDefault(player);
        int tiers = WorldTier.values().length;
        float[] health = new float[tiers];
        float[] damage = new float[tiers];
        float[] luck = new float[tiers];
        float[] xp = new float[tiers];
        float[] eterna = new float[tiers];
        for (WorldTier tier : WorldTier.values()) {
            int i = tier.ordinal();
            health[i] = (float) TierConfig.healthMult(tier);
            damage[i] = (float) TierConfig.damageMult(tier);
            luck[i] = (float) TierConfig.luckBonus(tier);
            xp[i] = (float) TierConfig.xpMult(tier);
            eterna[i] = (float) TierConfig.maxEterna(tier);
        }
        ModNetwork.sendToClient(player, new SyncTierPacket(
                data.current().ordinal(), data.unlockedMask(), health, damage, luck, xp, eterna));
    }

    /** Applies the luck bonus for the player's current tier. Idempotent. */
    public static void applyPlayerBonuses(ServerPlayer player) {
        AttributeInstance luck = player.getAttribute(Attributes.LUCK);
        if (luck == null) {
            return;
        }
        luck.removeModifier(LUCK_MODIFIER_ID);
        double bonus = TierConfig.luckBonus(currentTier(player));
        if (bonus != 0.0) {
            luck.addTransientModifier(new AttributeModifier(
                    LUCK_MODIFIER_ID, "World tier luck", bonus, AttributeModifier.Operation.ADDITION));
        }
    }

    /**
     * Attempts to activate a tier. Validates the unlock on the server.
     *
     * @param notify send chat feedback to the player
     * @return true if the tier is now active
     */
    public static boolean trySetTier(ServerPlayer player, WorldTier tier, boolean notify) {
        TierData data = TierCapability.getOrDefault(player);
        if (!data.isUnlocked(tier)) {
            if (notify) {
                player.sendSystemMessage(Component.translatable(
                        "message.apothic_world_tiers.tier_locked",
                        Component.translatable(tier.translationKey())));
            }
            sync(player);
            return false;
        }
        data.setCurrent(tier);
        applyPlayerBonuses(player);
        sync(player);
        if (notify) {
            player.sendSystemMessage(Component.translatable(
                    "message.apothic_world_tiers.tier_activated",
                    Component.translatable(tier.translationKey()).withStyle(tier.color())));
        }
        return true;
    }

    /** Force-unlocks a tier (commands / unlock evaluation). Returns true if newly unlocked. */
    public static boolean unlock(ServerPlayer player, WorldTier tier, boolean notify) {
        TierData data = TierCapability.getOrDefault(player);
        if (!data.unlock(tier)) {
            return false;
        }
        awardAdvancement(player, tier);
        if (notify) {
            player.sendSystemMessage(Component.translatable(
                    "message.apothic_world_tiers.tier_unlocked",
                    Component.translatable(tier.translationKey()).withStyle(tier.color())));
        }
        if (!TierConfig.ALLOW_MANUAL_SWITCHING.get()) {
            data.setCurrent(tier);
            applyPlayerBonuses(player);
        }
        sync(player);
        return true;
    }

    private static void awardAdvancement(ServerPlayer player, WorldTier tier) {
        award(player, new ResourceLocation(ApothicWorldTiers.MOD_ID, "root"));
        award(player, new ResourceLocation(
                ApothicWorldTiers.MOD_ID, "tier/" + tier.id()));
    }

    private static void award(ServerPlayer player, ResourceLocation id) {
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, "unlock");
        }
    }

    /**
     * Re-checks unlock conditions against the player's equipment and kill flags.
     * Called periodically and after relevant kills. Safe to call often.
     */
    public static void evaluateUnlocks(ServerPlayer player) {
        TierData data = TierCapability.getOrDefault(player);

        if (!data.obtainedAffixItem() && hasAnyAffixItem(player)) {
            data.setObtainedAffixItem(true);
            awardAdvancement(player, WorldTier.HAVEN);
            sync(player);
        }

        // Sequential progression: a tier can only unlock after the previous one.
        if (data.isUnlocked(WorldTier.HAVEN)
                && fullSetAtLeast(player, AffixRarity.COMMON)) {
            unlock(player, WorldTier.FRONTIER, true);
        }
        if (data.isUnlocked(WorldTier.FRONTIER)
                && fullSetAtLeast(player, AffixRarity.UNCOMMON)
                && (!TierConfig.REQUIRE_BOSS_KILL.get() || data.killedApothBoss())) {
            unlock(player, WorldTier.ASCENT, true);
        }
        if (data.isUnlocked(WorldTier.ASCENT)
                && fullSetAtLeast(player, AffixRarity.RARE)
                && (!TierConfig.REQUIRE_WITHER_KILL.get() || data.killedWither())) {
            unlock(player, WorldTier.SUMMIT, true);
        }
        if (data.isUnlocked(WorldTier.SUMMIT)
                && fullSetAtLeast(player, AffixRarity.EPIC)
                && (!TierConfig.REQUIRE_DRAGON_KILL.get() || data.killedDragon())) {
            unlock(player, WorldTier.PINNACLE, true);
        }
    }

    private static boolean hasAnyAffixItem(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (AffixRarity.of(stack) != null) {
                return true;
            }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (AffixRarity.of(player.getItemBySlot(slot)) != null) {
                return true;
            }
        }
        return false;
    }

    /** All four armor pieces plus a weapon in either hand, each at least the given rarity. */
    public static boolean fullSetAtLeast(Player player, AffixRarity minimum) {
        EquipmentSlot[] armor = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : armor) {
            AffixRarity rarity = AffixRarity.of(player.getItemBySlot(slot));
            if (rarity == null || !rarity.atLeast(minimum)) {
                return false;
            }
        }
        AffixRarity main = AffixRarity.of(player.getMainHandItem());
        AffixRarity off = AffixRarity.of(player.getOffhandItem());
        return (main != null && main.atLeast(minimum))
                || (off != null && off.atLeast(minimum));
    }
}
