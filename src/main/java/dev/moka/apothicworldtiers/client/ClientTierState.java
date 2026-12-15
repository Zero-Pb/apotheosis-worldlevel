package dev.moka.apothicworldtiers.client;

import dev.moka.apothicworldtiers.network.SyncTierPacket;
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

    /** Eterna cap; the corresponding enchanting level cap is twice this. */
    public static float maxEterna(WorldTier tier) {
        return maxEterna[tier.ordinal()];
    }
}
