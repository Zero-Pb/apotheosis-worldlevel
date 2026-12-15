package dev.moka.apothicworldtiers.network;

import java.util.function.Supplier;

import dev.moka.apothicworldtiers.client.ClientTierState;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Server -> client: authoritative tier state plus config values the GUI displays. */
public class SyncTierPacket {

    private final int currentOrdinal;
    private final int unlockedMask;
    private final float[] healthMult;
    private final float[] damageMult;
    private final float[] luckBonus;
    private final float[] xpMult;
    private final float[] maxEterna;

    public SyncTierPacket(int currentOrdinal, int unlockedMask,
                          float[] healthMult, float[] damageMult,
                          float[] luckBonus, float[] xpMult, float[] maxEterna) {
        this.currentOrdinal = currentOrdinal;
        this.unlockedMask = unlockedMask;
        this.healthMult = healthMult;
        this.damageMult = damageMult;
        this.luckBonus = luckBonus;
        this.xpMult = xpMult;
        this.maxEterna = maxEterna;
    }

    public static void encode(SyncTierPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.currentOrdinal);
        buf.writeVarInt(packet.unlockedMask);
        int tiers = WorldTier.values().length;
        for (int i = 0; i < tiers; i++) {
            buf.writeFloat(packet.healthMult[i]);
            buf.writeFloat(packet.damageMult[i]);
            buf.writeFloat(packet.luckBonus[i]);
            buf.writeFloat(packet.xpMult[i]);
            buf.writeFloat(packet.maxEterna[i]);
        }
    }

    public static SyncTierPacket decode(FriendlyByteBuf buf) {
        int current = buf.readVarInt();
        int mask = buf.readVarInt();
        int tiers = WorldTier.values().length;
        float[] health = new float[tiers];
        float[] damage = new float[tiers];
        float[] luck = new float[tiers];
        float[] xp = new float[tiers];
        float[] eterna = new float[tiers];
        for (int i = 0; i < tiers; i++) {
            health[i] = buf.readFloat();
            damage[i] = buf.readFloat();
            luck[i] = buf.readFloat();
            xp[i] = buf.readFloat();
            eterna[i] = buf.readFloat();
        }
        return new SyncTierPacket(current, mask, health, damage, luck, xp, eterna);
    }

    public static void handle(SyncTierPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientTierState.update(packet)));
        ctx.setPacketHandled(true);
    }

    public int currentOrdinal() {
        return currentOrdinal;
    }

    public int unlockedMask() {
        return unlockedMask;
    }

    public float[] healthMult() {
        return healthMult;
    }

    public float[] damageMult() {
        return damageMult;
    }

    public float[] luckBonus() {
        return luckBonus;
    }

    public float[] xpMult() {
        return xpMult;
    }

    public float[] maxEterna() {
        return maxEterna;
    }
}
