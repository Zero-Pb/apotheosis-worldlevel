package dev.moka.apothicworldtiers.tier;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * Apotheosis 7.x affix rarities, read from item NBT ({@code affix_data.rarity})
 * so this mod does not need to link against Apotheosis internals for checks.
 */
public enum AffixRarity {
    COMMON("common"),
    UNCOMMON("uncommon"),
    RARE("rare"),
    EPIC("epic"),
    MYTHIC("mythic"),
    ANCIENT("ancient");

    private final String id;

    AffixRarity(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /** Returns the rarity stored on the stack, or {@code null} if it is not an affix item. */
    public static AffixRarity of(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return null;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("affix_data", CompoundTag.TAG_COMPOUND)) {
            return null;
        }
        CompoundTag affixData = tag.getCompound("affix_data");
        if (!affixData.contains("rarity", CompoundTag.TAG_STRING)) {
            return null;
        }
        return byId(affixData.getString("rarity"));
    }

    /** Accepts both {@code "apotheosis:rare"} and plain {@code "rare"}. */
    public static AffixRarity byId(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String path = raw;
        int colon = raw.indexOf(':');
        if (colon >= 0) {
            path = raw.substring(colon + 1);
        }
        for (AffixRarity rarity : values()) {
            if (rarity.id.equalsIgnoreCase(path)) {
                return rarity;
            }
        }
        return null;
    }

    public boolean atLeast(AffixRarity other) {
        return other != null && this.ordinal() >= other.ordinal();
    }
}
