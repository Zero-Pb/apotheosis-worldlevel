package dev.moka.apothicworldtiers.event;

import java.util.UUID;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.tier.TierManager;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Scales hostile mobs by the tier of the nearest player at spawn time.
 * The tier is recorded in the entity's persistent data so lowering your tier
 * afterwards does not weaken already-spawned mobs, and so chunk reloads keep
 * the same scaling. Attribute modifiers use fixed UUIDs and are re-applied
 * idempotently on every join.
 */
@Mod.EventBusSubscriber(modid = ApothicWorldTiers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobScalingEvents {

    static final String TAG_TIER = "awt_tier";
    static final String TAG_SCALED = "awt_scaled";

    private static final UUID HEALTH_ID = UUID.fromString("b1d3f2a5-4e6a-4b7c-8d9e-2f3a4b5c6d7e");
    private static final UUID DAMAGE_ID = UUID.fromString("c2e4a3b6-5f7b-4c8d-9e0f-3a4b5c6d7e8f");
    private static final UUID SPEED_ID = UUID.fromString("d3f5b4c7-6a8c-4d9e-0f1a-4b5c6d7e8f9a");
    private static final UUID ARMOR_ID = UUID.fromString("e4a6c5d8-7b9d-4e0f-1a2b-5c6d7e8f9a0b");
    private static final UUID TOUGHNESS_ID = UUID.fromString("f5b7d6e9-8c0e-4f1a-2b3c-6d7e8f9a0b1c");
    private static final UUID KB_ID = UUID.fromString("a6c8e7f0-9d1f-4a2b-3c4d-7e8f9a0b1c2d");

    private MobScalingEvents() {
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !TierConfig.MOB_SCALING.get()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Mob mob) || !(entity instanceof Enemy)) {
            return;
        }

        CompoundTag persistent = mob.getPersistentData();
        WorldTier tier;
        boolean firstJoin = !persistent.contains(TAG_TIER);
        if (firstJoin) {
            tier = TierManager.nearestPlayerTier(event.getLevel(),
                    mob.getX(), mob.getY(), mob.getZ(),
                    TierConfig.MOB_TIER_SEARCH_RADIUS.get());
            persistent.putInt(TAG_TIER, tier.ordinal());
        } else {
            tier = WorldTier.byOrdinal(persistent.getInt(TAG_TIER));
        }

        if (tier == WorldTier.HAVEN) {
            return;
        }
        applyScaling(mob, tier, firstJoin && !persistent.getBoolean(TAG_SCALED));
        persistent.putBoolean(TAG_SCALED, true);
    }

    private static void applyScaling(Mob mob, WorldTier tier, boolean healToScale) {
        double factor = isBossLike(mob) ? TierConfig.BOSS_SCALING_FACTOR.get() : 1.0;

        double healthMult = scale(TierConfig.healthMult(tier), factor);
        double damageMult = scale(TierConfig.damageMult(tier), factor);
        double speedMult = scale(TierConfig.speedMult(tier), factor);

        float oldMaxHealth = mob.getMaxHealth();
        applyMultiplier(mob, Attributes.MAX_HEALTH, HEALTH_ID, "World tier health", healthMult);
        applyMultiplier(mob, Attributes.ATTACK_DAMAGE, DAMAGE_ID, "World tier damage", damageMult);
        applyMultiplier(mob, Attributes.MOVEMENT_SPEED, SPEED_ID, "World tier speed", speedMult);
        applyAddition(mob, Attributes.ARMOR, ARMOR_ID, "World tier armor",
                TierConfig.armorBonus(tier) * factor);
        applyAddition(mob, Attributes.ARMOR_TOUGHNESS, TOUGHNESS_ID, "World tier toughness",
                TierConfig.toughnessBonus(tier) * factor);
        applyAddition(mob, Attributes.KNOCKBACK_RESISTANCE, KB_ID, "World tier knockback resistance",
                TierConfig.knockbackResistBonus(tier) * factor);

        if (healToScale && mob.getMaxHealth() > oldMaxHealth && mob.getHealth() > 0) {
            float ratio = mob.getHealth() / oldMaxHealth;
            mob.setHealth(Math.min(mob.getMaxHealth(), mob.getMaxHealth() * ratio));
        }
    }

    private static double scale(double multiplier, double factor) {
        return 1.0 + (multiplier - 1.0) * factor;
    }

    private static boolean isBossLike(LivingEntity entity) {
        return PlayerTierEvents.isApotheosisBoss(entity)
                || entity.getAttributeBaseValue(Attributes.MAX_HEALTH) >= 100.0;
    }

    private static void applyMultiplier(Mob mob, Attribute attribute, UUID id, String name, double mult) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        if (mult != 1.0) {
            instance.addPermanentModifier(new AttributeModifier(
                    id, name, mult - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static void applyAddition(Mob mob, Attribute attribute, UUID id, String name, double amount) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        if (amount != 0.0) {
            instance.addPermanentModifier(new AttributeModifier(
                    id, name, amount, AttributeModifier.Operation.ADDITION));
        }
    }
}
