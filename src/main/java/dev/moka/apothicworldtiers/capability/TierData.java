package dev.moka.apothicworldtiers.capability;

import dev.moka.apothicworldtiers.tier.AffixRarity;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.nbt.CompoundTag;

/** Per-player world tier state. Server-authoritative; mirrored to the client for the GUI. */
public class TierData {

    /** Gear slots tracked for unlock progress, in GUI display order. */
    public static final int SLOT_HEAD = 0;
    public static final int SLOT_CHEST = 1;
    public static final int SLOT_LEGS = 2;
    public static final int SLOT_FEET = 3;
    public static final int SLOT_WEAPON = 4;
    public static final int SLOT_COUNT = 5;

    private WorldTier current = WorldTier.HAVEN;
    /** Bitmask of unlocked tiers by ordinal. Haven starts unlocked. */
    private int unlockedMask = 1 << WorldTier.HAVEN.ordinal();
    private boolean obtainedAffixItem;
    private boolean killedApothBoss;
    private boolean killedWither;
    private boolean killedDragon;
    /**
     * Highest affix rarity ordinal ever equipped in each gear slot
     * (-1 = never). Unlock progress accumulates per slot like the
     * advancement criteria in Apotheosis 8.x: equipping a piece once
     * clears that slot for good, no simultaneous full set needed.
     */
    private final int[] bestEquippedRarity = {-1, -1, -1, -1, -1};

    public WorldTier current() {
        return current;
    }

    public void setCurrent(WorldTier tier) {
        this.current = tier;
    }

    public boolean isUnlocked(WorldTier tier) {
        return (unlockedMask & (1 << tier.ordinal())) != 0;
    }

    /** @return true if this call newly unlocked the tier. */
    public boolean unlock(WorldTier tier) {
        int bit = 1 << tier.ordinal();
        if ((unlockedMask & bit) != 0) {
            return false;
        }
        unlockedMask |= bit;
        return true;
    }

    public int unlockedMask() {
        return unlockedMask;
    }

    public void setUnlockedMask(int mask) {
        this.unlockedMask = mask | (1 << WorldTier.HAVEN.ordinal());
    }

    public boolean obtainedAffixItem() {
        return obtainedAffixItem;
    }

    public void setObtainedAffixItem(boolean value) {
        this.obtainedAffixItem = value;
    }

    public boolean killedApothBoss() {
        return killedApothBoss;
    }

    public void setKilledApothBoss(boolean value) {
        this.killedApothBoss = value;
    }

    public boolean killedWither() {
        return killedWither;
    }

    public void setKilledWither(boolean value) {
        this.killedWither = value;
    }

    public boolean killedDragon() {
        return killedDragon;
    }

    public void setKilledDragon(boolean value) {
        this.killedDragon = value;
    }

    /** Highest rarity ordinal ever equipped in a slot, or -1 if never. */
    public int bestEquippedRarity(int slot) {
        return bestEquippedRarity[slot];
    }

    public int[] bestEquippedRarityCopy() {
        return bestEquippedRarity.clone();
    }

    /** Records an equipped affix item. @return true if progress advanced. */
    public boolean recordEquipped(int slot, AffixRarity rarity) {
        if (rarity == null || rarity.ordinal() <= bestEquippedRarity[slot]) {
            return false;
        }
        bestEquippedRarity[slot] = rarity.ordinal();
        return true;
    }

    public boolean slotCleared(int slot, AffixRarity minimum) {
        return minimum != null && bestEquippedRarity[slot] >= minimum.ordinal();
    }

    /** Every gear slot has been equipped at the given rarity at least once. */
    public boolean hasFullSetAtLeast(AffixRarity minimum) {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (!slotCleared(slot, minimum)) {
                return false;
            }
        }
        return true;
    }

    public void copyFrom(TierData other) {
        this.current = other.current;
        this.unlockedMask = other.unlockedMask;
        this.obtainedAffixItem = other.obtainedAffixItem;
        this.killedApothBoss = other.killedApothBoss;
        this.killedWither = other.killedWither;
        this.killedDragon = other.killedDragon;
        System.arraycopy(other.bestEquippedRarity, 0,
                this.bestEquippedRarity, 0, SLOT_COUNT);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("current", current.ordinal());
        tag.putInt("unlocked", unlockedMask);
        tag.putBoolean("obtainedAffix", obtainedAffixItem);
        tag.putBoolean("killedBoss", killedApothBoss);
        tag.putBoolean("killedWither", killedWither);
        tag.putBoolean("killedDragon", killedDragon);
        tag.putIntArray("bestEquipped", bestEquippedRarity.clone());
        return tag;
    }

    public void load(CompoundTag tag) {
        current = WorldTier.byOrdinal(tag.getInt("current"));
        setUnlockedMask(tag.getInt("unlocked"));
        obtainedAffixItem = tag.getBoolean("obtainedAffix");
        killedApothBoss = tag.getBoolean("killedBoss");
        killedWither = tag.getBoolean("killedWither");
        killedDragon = tag.getBoolean("killedDragon");
        // Saves from before per-slot progress have no array; default to
        // "never equipped" and backfill below from already-unlocked tiers.
        java.util.Arrays.fill(bestEquippedRarity, -1);
        if (tag.contains("bestEquipped", CompoundTag.TAG_INT_ARRAY)) {
            int[] saved = tag.getIntArray("bestEquipped");
            System.arraycopy(saved, 0, bestEquippedRarity, 0,
                    Math.min(saved.length, SLOT_COUNT));
        }
        for (WorldTier tier : WorldTier.values()) {
            AffixRarity required = tier.requiredRarity();
            if (required != null && isUnlocked(tier)) {
                for (int slot = 0; slot < SLOT_COUNT; slot++) {
                    recordEquipped(slot, required);
                }
            }
        }
        if (!isUnlocked(current)) {
            current = WorldTier.HAVEN;
        }
    }
}
