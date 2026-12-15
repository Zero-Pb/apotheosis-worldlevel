package dev.moka.apothicworldtiers.client;

import java.util.List;

import dev.moka.apothicworldtiers.network.ModNetwork;
import dev.moka.apothicworldtiers.network.RequestTierPacket;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Tier selection screen (Ctrl+T). Five columns, one per tier; locked tiers are
 * greyed out with their unlock condition shown. Activation is validated by
 * the server, this screen only sends a request.
 */
public class WorldTierScreen extends Screen {

    private static final int PANEL_TOP = 48;
    private static final int PANEL_HEIGHT = 168;
    private static final int PANEL_GAP = 6;

    public WorldTierScreen() {
        super(Component.translatable("screen.apothic_world_tiers.world_tier"));
    }

    private int panelWidth() {
        int total = Math.min(this.width - 32, 760);
        return (total - PANEL_GAP * (WorldTier.values().length - 1)) / WorldTier.values().length;
    }

    private int panelsLeft() {
        int total = panelWidth() * WorldTier.values().length
                + PANEL_GAP * (WorldTier.values().length - 1);
        return (this.width - total) / 2;
    }

    @Override
    protected void init() {
        super.init();
        int panelWidth = panelWidth();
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
                    .bounds(x + 4, PANEL_TOP + PANEL_HEIGHT - 24, panelWidth - 8, 20)
                    .build();
            button.active = unlocked && !active;
            this.addRenderableWidget(button);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.apothic_world_tiers.current",
                        Component.translatable(ClientTierState.current().translationKey())
                                .withStyle(ClientTierState.current().color())),
                this.width / 2, 34, 0xCCCCCC);

        int panelWidth = panelWidth();
        int left = panelsLeft();
        for (WorldTier tier : WorldTier.values()) {
            int x = left + tier.ordinal() * (panelWidth + PANEL_GAP);
            boolean unlocked = ClientTierState.isUnlocked(tier);
            boolean active = ClientTierState.current() == tier;

            int border = active ? 0xFFFFD75E : unlocked ? 0xFF8A8A8A : 0xFF3A3A3A;
            int fill = unlocked ? 0xC0202020 : 0xC0141414;
            graphics.fill(x, PANEL_TOP, x + panelWidth, PANEL_TOP + PANEL_HEIGHT, fill);
            graphics.renderOutline(x, PANEL_TOP, panelWidth, PANEL_HEIGHT, border);

            int textColor = unlocked ? 0xFFFFFF : 0x777777;
            Component name = Component.translatable(tier.translationKey())
                    .withStyle(tier.color());
            graphics.drawCenteredString(this.font, name,
                    x + panelWidth / 2, PANEL_TOP + 8, textColor);

            int lineY = PANEL_TOP + 26;
            lineY = drawWrapped(graphics,
                    Component.translatable(tier.unlockKey()),
                    x + 6, lineY, panelWidth - 12, unlocked ? 0xBBBBBB : 0x666666);
            lineY += 6;
            lineY = drawWrapped(graphics, Component.translatable(
                    "screen.apothic_world_tiers.effects",
                    formatMult(ClientTierState.healthMult(tier)),
                    formatMult(ClientTierState.damageMult(tier))),
                    x + 6, lineY, panelWidth - 12, textColor);
            lineY = drawWrapped(graphics, Component.translatable(
                    "screen.apothic_world_tiers.bonuses",
                    formatBonus(ClientTierState.luckBonus(tier)),
                    formatMult(ClientTierState.xpMult(tier))),
                    x + 6, lineY, panelWidth - 12, textColor);
            drawWrapped(graphics, Component.translatable(
                    "screen.apothic_world_tiers.max_eterna",
                    Math.round(ClientTierState.maxEterna(tier) * 2)),
                    x + 6, lineY, panelWidth - 12, textColor);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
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
