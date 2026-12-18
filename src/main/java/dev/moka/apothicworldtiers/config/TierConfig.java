package dev.moka.apothicworldtiers.config;

import java.util.List;

import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Server config. Gameplay values live on the server; the values needed for the
 * client GUI are sent to clients in the sync packet.
 */
public final class TierConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue MOB_SCALING;
    public static final ForgeConfigSpec.BooleanValue LOOT_ADJUSTMENT;
    public static final ForgeConfigSpec.BooleanValue DIMENSION_RULES;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_CAP;
    public static final ForgeConfigSpec.BooleanValue ALLOW_MANUAL_SWITCHING;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_BOSS_KILL;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_WITHER_KILL;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_DRAGON_KILL;
    public static final ForgeConfigSpec.DoubleValue BOSS_SCALING_FACTOR;
    public static final ForgeConfigSpec.IntValue MOB_TIER_SEARCH_RADIUS;
    public static final ForgeConfigSpec.BooleanValue EXPAND_RARITY_CAP;
    public static final ForgeConfigSpec.IntValue BOSS_SPAWN_COOLDOWN;

    private static final int TIERS = WorldTier.values().length;

    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] HEALTH_MULT = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] DAMAGE_MULT = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] SPEED_MULT = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] ARMOR_BONUS = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] TOUGHNESS_BONUS = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] KNOCKBACK_RESIST_BONUS = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] LUCK_BONUS = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] XP_MULT = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] MAX_ETERNA = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.ConfigValue<List<? extends Double>>[] RARITY_WEIGHTS =
            new ForgeConfigSpec.ConfigValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.IntValue[] MIN_RARITY = new ForgeConfigSpec.IntValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.IntValue[] MAX_RARITY = new ForgeConfigSpec.IntValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] BOSS_SPAWN_CHANCE = new ForgeConfigSpec.DoubleValue[TIERS];
    @SuppressWarnings("unchecked")
    private static final ForgeConfigSpec.DoubleValue[] AFFIX_EQUIP_CHANCE = new ForgeConfigSpec.DoubleValue[TIERS];

    // Defaults per tier: Haven, Frontier, Ascent, Summit, Pinnacle.
    private static final double[] DEF_HEALTH = {1.0, 1.25, 1.6, 2.1, 2.8};
    private static final double[] DEF_DAMAGE = {1.0, 1.15, 1.35, 1.6, 1.9};
    private static final double[] DEF_SPEED = {1.0, 1.02, 1.05, 1.08, 1.12};
    private static final double[] DEF_ARMOR = {0.0, 1.0, 2.0, 4.0, 6.0};
    private static final double[] DEF_TOUGHNESS = {0.0, 0.0, 1.0, 2.0, 4.0};
    private static final double[] DEF_KB = {0.0, 0.05, 0.1, 0.2, 0.3};
    private static final double[] DEF_LUCK = {0.0, 1.0, 2.0, 3.0, 5.0};
    private static final double[] DEF_XP = {1.0, 1.1, 1.2, 1.35, 1.5};
    // Rarity ordinals: 0 common, 1 uncommon, 2 rare, 3 epic, 4 mythic, 5 ancient.
    private static final int[] DEF_MIN_RARITY = {0, 0, 1, 2, 3};
    private static final int[] DEF_MAX_RARITY = {2, 3, 4, 4, 5};
    private static final double[] DEF_BOSS_CHANCE = {0.0, 0.003, 0.005, 0.008, 0.012};
    private static final double[] DEF_AFFIX_EQUIP_CHANCE = {0.0, 0.02, 0.04, 0.06, 0.08};
    private static final List<List<Double>> DEF_WEIGHTS = List.of(
            List.of(40.0, 30.0, 20.0, 8.0, 2.0, 0.0),
            List.of(25.0, 35.0, 25.0, 12.0, 3.0, 0.0),
            List.of(12.0, 28.0, 35.0, 20.0, 5.0, 0.0),
            List.of(5.0, 18.0, 35.0, 32.0, 9.0, 1.0),
            List.of(2.0, 8.0, 25.0, 40.0, 20.0, 5.0));

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("general");
        MOB_SCALING = builder
                .comment("Scale hostile mob attributes by the tier of the nearest player at spawn time.")
                .define("mobScaling", true);
        LOOT_ADJUSTMENT = builder
                .comment("Bias affix item rarity rolls by world tier. How this combines with Apotheosis' dimension-based rarity limits is controlled by dimensionRules below. If false and dimensionRules is true, rarity rolls are entirely Apotheosis' original behaviour.")
                .define("lootAdjustment", true);
        DIMENSION_RULES = builder
                .comment("Apply Apotheosis' dimension-based rarity limits (the per-dimension rarity clamp) on top of world tiers.",
                        "true (default): dimension limits and the tier window are combined, as before. expandRarityCap controls whether a high tier may raise the maximum above the dimension limit.",
                        "false: dimension limits are ignored and rarity is rolled from the world tier window only (lootAdjustment=true), or with Apotheosis' original weights and no clamp at all (lootAdjustment=false). Note the clamp also carries explicit loot-entry limits, which are ignored too since they cannot be told apart from dimension limits.",
                        "Only rolls with a player tier context are affected; context-free rolls keep Apotheosis' original behaviour either way.")
                .define("dimensionRules", true);
        ENCHANTING_CAP = builder
                .comment("Cap enchanting Eterna by world tier (30/45/60/75/100 by default).")
                .define("enchantingCap", true);
        ALLOW_MANUAL_SWITCHING = builder
                .comment("Allow players to switch between unlocked tiers in the Ctrl+T screen.")
                .define("allowManualSwitching", true);
        REQUIRE_BOSS_KILL = builder
                .comment("Ascent unlock requires defeating an Apotheosis boss.")
                .define("requireBossKillForAscent", true);
        REQUIRE_WITHER_KILL = builder
                .comment("Summit unlock requires defeating the Wither.")
                .define("requireWitherKillForSummit", true);
        REQUIRE_DRAGON_KILL = builder
                .comment("Pinnacle unlock requires defeating the Ender Dragon.")
                .define("requireDragonKillForPinnacle", true);
        BOSS_SCALING_FACTOR = builder
                .comment("Fraction of the tier scaling applied to boss-like entities (Apotheosis bosses or 100+ base health). 1.0 = full scaling.")
                .defineInRange("bossScalingFactor", 0.5, 0.0, 1.0);
        EXPAND_RARITY_CAP = builder
                .comment("Only used when dimensionRules=true. Allow a high world tier to raise the maximum affix rarity above Apotheosis' dimension/entry limits. If false, tiers only bias rolls within the original limits.")
                .define("expandRarityCap", true);
        BOSS_SPAWN_COOLDOWN = builder
                .comment("Cooldown in ticks between extra tier-driven Apotheosis boss spawns, per dimension.")
                .defineInRange("bossSpawnCooldownTicks", 6000, 0, 72000);
        MOB_TIER_SEARCH_RADIUS = builder
                .comment("Radius in blocks searched for the nearest player when a mob spawns. No player in range means Haven scaling.")
                .defineInRange("mobTierSearchRadius", 128, 8, 512);
        builder.pop();

        for (WorldTier tier : WorldTier.values()) {
            int i = tier.ordinal();
            builder.push("tier." + tier.id());
            HEALTH_MULT[i] = builder.comment("Hostile mob max health multiplier.")
                    .defineInRange("healthMultiplier", DEF_HEALTH[i], 0.1, 100.0);
            DAMAGE_MULT[i] = builder.comment("Hostile mob attack damage multiplier.")
                    .defineInRange("damageMultiplier", DEF_DAMAGE[i], 0.1, 100.0);
            SPEED_MULT[i] = builder.comment("Hostile mob movement speed multiplier.")
                    .defineInRange("speedMultiplier", DEF_SPEED[i], 0.1, 10.0);
            ARMOR_BONUS[i] = builder.comment("Flat armor bonus for hostile mobs.")
                    .defineInRange("armorBonus", DEF_ARMOR[i], 0.0, 100.0);
            TOUGHNESS_BONUS[i] = builder.comment("Flat armor toughness bonus for hostile mobs.")
                    .defineInRange("toughnessBonus", DEF_TOUGHNESS[i], 0.0, 100.0);
            KNOCKBACK_RESIST_BONUS[i] = builder.comment("Flat knockback resistance bonus for hostile mobs (0..1).")
                    .defineInRange("knockbackResistanceBonus", DEF_KB[i], 0.0, 1.0);
            LUCK_BONUS[i] = builder.comment("Luck attribute bonus granted to players on this tier.")
                    .defineInRange("luckBonus", DEF_LUCK[i], 0.0, 100.0);
            XP_MULT[i] = builder.comment("Experience gain multiplier for players on this tier.")
                    .defineInRange("xpMultiplier", DEF_XP[i], 0.1, 10.0);
            MAX_ETERNA[i] = builder.comment("Maximum enchanting Eterna on this tier (Apotheosis 7.x scale: 50 Eterna = level 100).")
                    .defineInRange("maxEterna", tier.defaultMaxEnchantLevel() / 2.0, 1.0, 200.0);
            MIN_RARITY[i] = builder.comment("Lowest affix rarity ordinal this tier rolls (0 common .. 5 ancient). Combined with dimension rules.")
                    .defineInRange("minRarity", DEF_MIN_RARITY[i], 0, 5);
            MAX_RARITY[i] = builder.comment("Highest affix rarity ordinal this tier rolls (0 common .. 5 ancient). Combined with dimension rules.")
                    .defineInRange("maxRarity", DEF_MAX_RARITY[i], 0, 5);
            RARITY_WEIGHTS[i] = builder
                    .comment("Relative weights for [common, uncommon, rare, epic, mythic, ancient] when this tier rolls affix rarity.")
                    .defineList("rarityWeights", DEF_WEIGHTS.get(i), o -> o instanceof Number);
            BOSS_SPAWN_CHANCE[i] = builder
                    .comment("Extra chance per natural hostile spawn to replace it with an Apotheosis boss (in addition to Apotheosis' own boss spawns).")
                    .defineInRange("bossSpawnChance", DEF_BOSS_CHANCE[i], 0.0, 1.0);
            AFFIX_EQUIP_CHANCE[i] = builder
                    .comment("Extra chance for a naturally spawned hostile mob to wear a guaranteed-drop affix item (in addition to Apotheosis' own chance).")
                    .defineInRange("affixEquipmentChance", DEF_AFFIX_EQUIP_CHANCE[i], 0.0, 1.0);
            builder.pop();
        }

        SPEC = builder.build();
    }

    private TierConfig() {
    }

    public static double healthMult(WorldTier tier) {
        return HEALTH_MULT[tier.ordinal()].get();
    }

    public static double damageMult(WorldTier tier) {
        return DAMAGE_MULT[tier.ordinal()].get();
    }

    public static double speedMult(WorldTier tier) {
        return SPEED_MULT[tier.ordinal()].get();
    }

    public static double armorBonus(WorldTier tier) {
        return ARMOR_BONUS[tier.ordinal()].get();
    }

    public static double toughnessBonus(WorldTier tier) {
        return TOUGHNESS_BONUS[tier.ordinal()].get();
    }

    public static double knockbackResistBonus(WorldTier tier) {
        return KNOCKBACK_RESIST_BONUS[tier.ordinal()].get();
    }

    public static double luckBonus(WorldTier tier) {
        return LUCK_BONUS[tier.ordinal()].get();
    }

    public static double xpMult(WorldTier tier) {
        return XP_MULT[tier.ordinal()].get();
    }

    public static double maxEterna(WorldTier tier) {
        return MAX_ETERNA[tier.ordinal()].get();
    }

    public static int minRarity(WorldTier tier) {
        return MIN_RARITY[tier.ordinal()].get();
    }

    public static int maxRarity(WorldTier tier) {
        return MAX_RARITY[tier.ordinal()].get();
    }

    public static double bossSpawnChance(WorldTier tier) {
        return BOSS_SPAWN_CHANCE[tier.ordinal()].get();
    }

    public static double affixEquipChance(WorldTier tier) {
        return AFFIX_EQUIP_CHANCE[tier.ordinal()].get();
    }

    /** Weight for a rarity ordinal on a tier; missing/short lists fall back to 0. */
    public static double rarityWeight(WorldTier tier, int rarityOrdinal) {
        List<? extends Double> weights = RARITY_WEIGHTS[tier.ordinal()].get();
        if (rarityOrdinal < 0 || rarityOrdinal >= weights.size()) {
            return 0.0;
        }
        Double w = weights.get(rarityOrdinal);
        return w == null ? 0.0 : Math.max(0.0, w);
    }
}
