package dev.moka.apothicworldtiers.network;

import java.util.function.Supplier;

import dev.moka.apothicworldtiers.config.TierConfig;
import dev.moka.apothicworldtiers.tier.TierManager;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client -> server: request to activate a tier. The server validates the unlock. */
public class RequestTierPacket {

    private final int tierOrdinal;

    public RequestTierPacket(int tierOrdinal) {
        this.tierOrdinal = tierOrdinal;
    }

    public static void encode(RequestTierPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.tierOrdinal);
    }

    public static RequestTierPacket decode(FriendlyByteBuf buf) {
        return new RequestTierPacket(buf.readVarInt());
    }

    public static void handle(RequestTierPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            if (!TierConfig.ALLOW_MANUAL_SWITCHING.get()) {
                TierManager.sync(player);
                return;
            }
            WorldTier tier = WorldTier.byOrdinal(packet.tierOrdinal);
            TierManager.trySetTier(player, tier, true);
        });
        ctx.setPacketHandled(true);
    }
}
