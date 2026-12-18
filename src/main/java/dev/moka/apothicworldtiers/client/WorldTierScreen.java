package dev.moka.apothicworldtiers.client;

import java.util.List;

import dev.moka.apothicworldtiers.capability.TierData;
import dev.moka.apothicworldtiers.network.ModNetwork;
import dev.moka.apothicworldtiers.network.RequestTierPacket;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Tier selection screen (Ctrl+T). Five columns, one per tier. Each column
 * shows the tier status (active / unlocked / locked), the unlock condition
 * as a per-slot checklist (a slot stays cleared once equipped at the
 * required rarity, like Apotheosis 8.x), the kill requirement, and the
 * tier effects. Activation is validated by the server; this screen only
 * sends a request and displays the synced progress.
 */
public class WorldTierScreen extends Screen {

    private static final int PANEL_TOP = 44;
    private static final int PANEL_GAP = 6;
    private static final int COLOR_DONE = 0xFF7DFF8A;
    private static final int COLOR_PENDING = 0xFF9A9A9A;

    private static final String[] SLOT_KEYS = {
            "screen.apothic_world_tiers.slot.head",
            "screen.apothic_world_tiers.slot.chest",
            "screen.apothic_world_tiers.slot.legs",
            "screen.apothic_world_tiers.slot.feet",
            "screen.apothic_world_tiers.slot.weapon"};

    /** Detects server syncs while the screen is open so buttons refresh. */
    private int lastStateSignature;

    public WorldTierScreen() {
        super(Component.translatable("screen.apothic_world_tiers.world_tier"));
    }

    private int panelWidth() {
        int total = Math.min(this.width - 32, 760);
        return (total - PANEL_GAP * (WorldTier.values().length - 1)) / WorldTier.values().length;
    }

    private int panelHeight() {
        return Math.min(216, this.height - PANEL_TOP - 14);
    }

    private int panelsLeft() {
        int total = panelWidth() * WorldTier.values().length
                + PANEL_GAP * (WorldTier.values().length - 1);
        return (this.width - total) / 2;
    }

    private int stateSignature() {
        int signature = ClientTierState.current().ordinal();
        for (WorldTier tier : WorldTier.values()) {
            signature = signature * 31 + (ClientTierState.isUnlocked(tier) ? 1 : 0);
        }
        return signature;
    }

    @Override
    protected void init() {
        super.init();
        lastStateSignature = stateSignature();
        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = panelsLeft();
        for (WorldTier tier : WorldTier.values()) {
            int x = left + tier.ordinal() * (panelWidth + PANEL_GAP);
            boolean unlocked = ClientTierState.isUnlocked(tier);
            boolean active = ClientTierState.current() == tier;
            Component label = active
                    ? Component.translatable("screen.apothic_world_tiers.active")
                    : unlocked
                            ? Component.translatable("screen.apothic_world_tiers.activate")
                            : Component.translatable("screen.apothic_world_tiers.locked");
            Button button = Button.builder(label, b -> {
                        ModNetwork.sendToServer(new RequestTierPacket(tier.ordinal()));
                        // Optimistic close; the server sync packet corrects state if rejected.
                        this.onClose();
                    })
                    .bounds(x + 4, PANEL_TOP + panelHeight - 24, panelWidth - 8, 20)
                    .build();
            button.active = unlocked && !active;
            this.addRenderableWidget(button);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (stateSignature() != lastStateSignature) {
            this.rebuildWidgets();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.apothic_world_tiers.current",
                        Component.translatable(ClientTierState.current().translationKey())
                                .withStyle(ClientTierState.current().color())),
                this.width / 2, 28, 0xCCCCCC);

        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = panelsLeft();
        for (WorldTier tier : WorldTier.values()) {
            int x = left + tier.ordinal() * (panelWidth + PANEL_GAP);
            renderPanel(graphics, tier, x, panelWidth, panelHeight);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderPanel(GuiGraphics graphics, WorldTier tier,
                             int x, int panelWidth, int panelHeight) {
        boolean unlocked = ClientTierState.isUnlocked(tier);
        boolean active = ClientTierState.current() == tier;

        int border = active ? 0xFFFFD75E : unlocked ? 0xFFB0B0B0 : 0xFF4A4A4A;
        int fill = active ? 0xD02A2410 : unlocked ? 0xC0202020 : 0xC0161616;
        graphics.fill(x, PANEL_TOP, x + panelWidth, PANEL_TOP + panelHeight, fill);
        graphics.renderOutline(x, PANEL_TOP, panelWidth, panelHeight, border);
        if (active) {
            // Double border so the current tier stands out at a glance.
            graphics.renderOutline(x + 2, PANEL_TOP + 2,
                    panelWidth - 4, panelHeight - 4, border);
        }

        int textX = x + 6;
        int textWidth = panelWidth - 12;
        Component name = Component.translatable(tier.translationKey())
                .withStyle(tier.color());
        graphics.drawCenteredString(this.font, name,
                x + panelWidth / 2, PANEL_TOP + 7, 0xFFFFFF);

        Component status = active
                ? Component.translatable("screen.apothic_world_tiers.status.active")
                : unlocked
                        ? Component.translatable("screen.apothic_world_tiers.status.unlocked")
                        : Component.translatable("screen.apothic_world_tiers.status.locked");
        int statusColor = active ? 0xFFFFD75E : unlocked ? COLOR_DONE : 0xFFFF8A7D;
        graphics.drawCenteredString(this.font, status,
                x + panelWidth / 2, PANEL_TOP + 19, statusColor);

        int lineY = PANEL_TOP + 33;
        lineY = drawWrapped(graphics,
                Component.translatable(tier.unlockKey()),
                textX, lineY, textWidth, 0xFFBBBBBB);
        lineY += 4;

        lineY = drawChecklist(graphics, tier, unlocked, textX, lineY);

        // Effects are anchored above the button so columns line up.
        int effectsY = PANEL_TOP + panelHeight - 62;
        drawWrapped(graphics, Component.translatable(
                "screen.apothic_world_tiers.effects_compact",
                formatMult(ClientTierState.healthMult(tier)),
                formatMult(ClientTierState.damageMult(tier))),
                textX, effectsY, textWidth, 0xFFDDDDDD);
        drawWrapped(graphics, Component.translatable(
                "screen.apothic_world_tiers.bonuses_compact",
                formatBonus(ClientTierState.luckBonus(tier)),
                formatMult(ClientTierState.xpMult(tier))),
                textX, effectsY + 12, textWidth, 0xFFDDDDDD);
        drawWrapped(graphics, Component.translatable(
                "screen.apothic_world_tiers.max_eterna_compact",
                Math.round(ClientTierState.maxEterna(tier) * 2)),
                textX, effectsY + 24, textWidth, 0xFFDDDDDD);
    }

    /** Per-slot / kill checklist for the tier's unlock condition. */
    private int drawChecklist(GuiGraphics graphics, WorldTier tier, boolean unlocked,
                              int x, int y) {
        if (tier == WorldTier.HAVEN) {
            boolean done = unlocked || ClientTierState.obtainedAffixItem();
            return drawCheckLine(graphics, done,
                    Component.translatable("screen.apothic_world_tiers.require.affix_item"),
                    x, y);
        }

        for (int slot = 0; slot < TierData.SLOT_COUNT; slot++) {
            boolean done = unlocked || ClientTierState.slotCleared(tier, slot);
            y = drawCheckLine(graphics, done,
                    Component.translatable(SLOT_KEYS[slot]), x, y);
        }

        if (ClientTierState.hasKillRequirement(tier)) {
            String killKey = switch (tier) {
                case ASCENT -> "screen.apothic_world_tiers.require.boss";
                case SUMMIT -> "screen.apothic_world_tiers.require.wither";
                default -> "screen.apothic_world_tiers.require.dragon";
            };
            Component label = Component.translatable(killKey);
            if (!ClientTierState.killRequiredByConfig(tier)) {
                label = Component.translatable(
                        "screen.apothic_world_tiers.require.optional", label);
            }
            boolean done = unlocked || ClientTierState.killCleared(tier)
                    || !ClientTierState.killRequiredByConfig(tier);
            y = drawCheckLine(graphics, done, label, x, y);
        }

        WorldTier previous = tier.previous();
        if (!unlocked && previous != null && !ClientTierState.isUnlocked(previous)) {
            y = drawCheckLine(graphics, false,
                    Component.translatable("screen.apothic_world_tiers.require.previous",
                            Component.translatable(previous.translationKey())),
                    x, y);
        }
        return y;
    }

    private int drawCheckLine(GuiGraphics graphics, boolean done,
                              Component label, int x, int y) {
        Component line = Component.literal(done ? "✓ " : "○ ").append(label);
        graphics.drawString(this.font, line, x, y,
                done ? COLOR_DONE : COLOR_PENDING, false);
        return y + this.font.lineHeight + 1;
    }

    private int drawWrapped(GuiGraphics graphics, Component text,
                            int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = this.font.split(text, width);
        for (FormattedCharSequence line : lines) {
            graphics.drawString(this.font, line, x, y, color, false);
            y += this.font.lineHeight + 1;
        }
        return y;
    }

    private static String formatMult(float mult) {
        return String.format(java.util.Locale.ROOT, "%.2fx", mult);
    }

    private static String formatBonus(float bonus) {
        return String.format(java.util.Locale.ROOT, "%+.0f", bonus);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
