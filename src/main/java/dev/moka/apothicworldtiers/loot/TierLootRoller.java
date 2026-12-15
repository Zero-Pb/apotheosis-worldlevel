package dev.moka.apothicworldtiers.loot;

import javax.annotation.Nullable;

import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.tier.WorldTier;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import dev.shadowsoffire.apotheosis.adventure.loot.RarityClamp;
import dev.shadowsoffire.apotheosis.adventure.loot.RarityRegistry;
import net.minecraft.util.RandomSource;

/**
 * Tier-biased rarity roll used by the {@code LootRarity.random} mixin.
 *
 * <p>The original clamp (dimension rules or an explicit loot-entry limit) and
 * the tier's rarity window are combined: the minimum is the higher of the two
 * minimums, and the maximum is the higher of the two maximums when
 * {@code expandRarityCap} is enabled. Within the resulting window, rarities
 * are picked by the tier's configured weights, with luck favouring higher
 * rarities.</p>
 *
 * @return the rolled rarity, or {@code null} to keep Apotheosis' original roll
 */
public final class TierLootRoller {

    private TierLootRoller() {
    }

    @Nullable
    public static LootRarity roll(RandomSource rand, float luck, @Nullable RarityClamp clamp) {
        if (!TierConfig.LOOT_ADJUSTMENT.get()) {
            return null;
        }
        WorldTier tier = LootTierContext.current();
        if (tier == null) {
            return null;
        }

        int rarityCount = RarityRegistry.INSTANCE.getOrderedRarities().size();
        if (rarityCount == 0) {
            return null;
        }
        int maxOrdinal = rarityCount - 1;

        int clampMin = 0;
        int clampMax = maxOrdinal;
        if (clamp != null) {
            if (clamp.getMinRarity() != null) {
                clampMin = clamp.getMinRarity().ordinal();
            }
            if (clamp.getMaxRarity() != null) {
                clampMax = clamp.getMaxRarity().ordinal();
            }
        }

        int tierMin = Math.min(TierConfig.minRarity(tier), maxOrdinal);
        int tierMax = Math.min(TierConfig.maxRarity(tier), maxOrdinal);

        int effectiveMax = TierConfig.EXPAND_RARITY_CAP.get()
                ? Math.max(clampMax, tierMax)
                : clampMax;
        int effectiveMin = Math.max(clampMin, tierMin);
        if (effectiveMin > effectiveMax) {
            effectiveMin = effectiveMax;
        }

        double total = 0.0;
        double[] weights = new double[rarityCount];
        for (int ordinal = effectiveMin; ordinal <= effectiveMax; ordinal++) {
            double weight = TierConfig.rarityWeight(tier, ordinal);
            // Luck tilts the roll towards higher rarities.
            weight *= 1.0 + Math.max(0.0f, luck) * 0.03 * ordinal;
            weights[ordinal] = weight;
            total += weight;
        }
        if (total <= 0.0) {
            return null;
        }

        double pick = rand.nextDouble() * total;
        for (int ordinal = effectiveMin; ordinal <= effectiveMax; ordinal++) {
            pick -= weights[ordinal];
            if (pick < 0.0) {
                return RarityRegistry.byOrdinal(ordinal).get();
            }
        }
        return RarityRegistry.byOrdinal(effectiveMax).get();
    }
}
