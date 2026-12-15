package dev.moka.apothicworldtiers.tier;

import net.minecraft.ChatFormatting;

/**
 * The five world tiers, mirroring the progression added to Apotheosis in 8.x
 * (Minecraft 1.21+) for use on Apotheosis 7.x (Minecraft 1.20.1).
 */
public enum WorldTier {
    HAVEN("haven", ChatFormatting.GREEN, 30),
    FRONTIER("frontier", ChatFormatting.AQUA, 45),
    ASCENT("ascent", ChatFormatting.BLUE, 60),
    SUMMIT("summit", ChatFormatting.LIGHT_PURPLE, 75),
    PINNACLE("pinnacle", ChatFormatting.GOLD, 100);

    private final String id;
    private final ChatFormatting color;
    private final int defaultMaxEnchantLevel;

    WorldTier(String id, ChatFormatting color, int defaultMaxEnchantLevel) {
        this.id = id;
        this.color = color;
        this.defaultMaxEnchantLevel = defaultMaxEnchantLevel;
    }

    public String id() {
        return id;
    }

    public ChatFormatting color() {
        return color;
    }

    public int defaultMaxEnchantLevel() {
        return defaultMaxEnchantLevel;
    }

    public String translationKey() {
        return "tier.apothic_world_tiers." + id;
    }

    public String unlockKey() {
        return "tier.apothic_world_tiers." + id + ".unlock";
    }

    public static WorldTier byOrdinal(int ordinal) {
        WorldTier[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return HAVEN;
        }
        return values[ordinal];
    }

    public static WorldTier byId(String id) {
        for (WorldTier tier : values()) {
            if (tier.id.equalsIgnoreCase(id)) {
                return tier;
            }
        }
        return null;
    }
}
