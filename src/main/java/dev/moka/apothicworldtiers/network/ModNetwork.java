package dev.moka.apothicworldtiers.network;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {

    // Bumped to "2" when SyncTierPacket gained unlock-progress fields;
    // client and server must run the same build.
    private static final String PROTOCOL = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ApothicWorldTiers.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SyncTierPacket.class,
                SyncTierPacket::encode, SyncTierPacket::decode, SyncTierPacket::handle,
                java.util.Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, RequestTierPacket.class,
                RequestTierPacket::encode, RequestTierPacket::decode, RequestTierPacket::handle,
                java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendToClient(ServerPlayer player, SyncTierPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToServer(RequestTierPacket packet) {
        CHANNEL.sendToServer(packet);
    }
}
