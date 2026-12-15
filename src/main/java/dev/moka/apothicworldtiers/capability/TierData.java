package dev.moka.apothicworldtiers.capability;

import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.nbt.CompoundTag;

/** Per-player world tier state. Server-authoritative; mirrored to the client for the GUI. */
public class TierData {

    private WorldTier current = WorldTier.HAVEN;
    /** Bitmask of unlocked tiers by ordinal. Haven starts unlocked. */
    private int unlockedMask = 1 << WorldTier.HAVEN.ordinal();
    private boolean obtainedAffixItem;
    private boolean killedApothBoss;
    private boolean killedWither;
    private boolean killedDragon;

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

    public void copyFrom(TierData other) {
        this.current = other.current;
        this.unlockedMask = other.unlockedMask;
        this.obtainedAffixItem = other.obtainedAffixItem;
        this.killedApothBoss = other.killedApothBoss;
        this.killedWither = other.killedWither;
        this.killedDragon = other.killedDragon;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("current", current.ordinal());
        tag.putInt("unlocked", unlockedMask);
        tag.putBoolean("obtainedAffix", obtainedAffixItem);
        tag.putBoolean("killedBoss", killedApothBoss);
        tag.putBoolean("killedWither", killedWither);
        tag.putBoolean("killedDragon", killedDragon);
        return tag;
    }

    public void load(CompoundTag tag) {
        current = WorldTier.byOrdinal(tag.getInt("current"));
        setUnlockedMask(tag.getInt("unlocked"));
        obtainedAffixItem = tag.getBoolean("obtainedAffix");
        killedApothBoss = tag.getBoolean("killedBoss");
        killedWither = tag.getBoolean("killedWither");
        killedDragon = tag.getBoolean("killedDragon");
        if (!isUnlocked(current)) {
            current = WorldTier.HAVEN;
        }
    }
}
