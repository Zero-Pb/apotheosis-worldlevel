package dev.moka.apothicworldtiers.client;

import dev.moka.apothicworldtiers.network.SyncTierPacket;
import dev.moka.apothicworldtiers.tier.AffixRarity;
import dev.moka.apothicworldtiers.tier.WorldTier;

/** Client-side mirror of the server tier state, used only for display. */
public final class ClientTierState {

    private static WorldTier current = WorldTier.HAVEN;
    private static int unlockedMask = 1 << WorldTier.HAVEN.ordinal();
    private static float[] healthMult = defaults(1.0f);
    private static float[] damageMult = defaults(1.0f);
    private static float[] luckBonus = defaults(0.0f);
    private static float[] xpMult = defaults(1.0f);
    private static float[] maxEterna = defaultEterna();
    private static int[] bestEquippedRarity = {-1, -1, -1, -1, -1};
    private static int progressFlags;
    private static int requireFlags;

    private ClientTierState() {
    }

    private static float[] defaults(float value) {
        float[] array = new float[WorldTier.values().length];
        java.util.Arrays.fill(array, value);
        return array;
    }

    private static float[] defaultEterna() {
        float[] array = new float[WorldTier.values().length];
        for (WorldTier tier : WorldTier.values()) {
            array[tier.ordinal()] = tier.defaultMaxEnchantLevel() / 2.0f;
        }
        return array;
    }

    public static void update(SyncTierPacket packet) {
        current = WorldTier.byOrdinal(packet.currentOrdinal());
        unlockedMask = packet.unlockedMask();
        healthMult = packet.healthMult();
        damageMult = packet.damageMult();
        luckBonus = packet.luckBonus();
        xpMult = packet.xpMult();
        maxEterna = packet.maxEterna();
        bestEquippedRarity = packet.bestEquippedRarity();
        progressFlags = packet.progressFlags();
        requireFlags = packet.requireFlags();
    }

    public static WorldTier current() {
        return current;
    }

    public static boolean isUnlocked(WorldTier tier) {
        return (unlockedMask & (1 << tier.ordinal())) != 0;
    }

    public static float healthMult(WorldTier tier) {
        return healthMult[tier.ordinal()];
    }

    public static float damageMult(WorldTier tier) {
        return damageMult[tier.ordinal()];
    }

    public static float luckBonus(WorldTier tier) {
        return luckBonus[tier.ordinal()];
    }

    public static float xpMult(WorldTier tier) {
        return xpMult[tier.ordinal()];
    }

    /** Highest rarity ordinal ever equipped in a gear slot, or -1 if never. */
    public static int bestEquippedRarity(int slot) {
        return bestEquippedRarity[slot];
    }

    /** Whether a gear slot already counts towards unlocking the tier. */
    public static boolean slotCleared(WorldTier tier, int slot) {
        AffixRarity required = tier.requiredRarity();
        return required != null && bestEquippedRarity[slot] >= required.ordinal();
    }

    public static boolean obtainedAffixItem() {
        return (progressFlags & SyncTierPacket.FLAG_OBTAINED_AFFIX) != 0;
    }

    /** Kill-progress flag bit for a tier, or 0 if the tier has no kill requirement. */
    private static int killFlag(WorldTier tier) {
        return switch (tier) {
            case ASCENT -> SyncTierPacket.FLAG_KILLED_BOSS;
            case SUMMIT -> SyncTierPacket.FLAG_KILLED_WITHER;
            case PINNACLE -> SyncTierPacket.FLAG_KILLED_DRAGON;
            default -> 0;
        };
    }

    public static boolean hasKillRequirement(WorldTier tier) {
        return killFlag(tier) != 0;
    }

    public static boolean killRequiredByConfig(WorldTier tier) {
        return (requireFlags & killFlag(tier)) != 0;
    }

    public static boolean killCleared(WorldTier tier) {
        return (progressFlags & killFlag(tier)) != 0;
    }

    /** Eterna cap; the corresponding enchanting level cap is twice this. */
    public static float maxEterna(WorldTier tier) {
        return maxEterna[tier.ordinal()];
    }
}
