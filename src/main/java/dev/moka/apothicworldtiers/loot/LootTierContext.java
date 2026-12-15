package dev.moka.apothicworldtiers.loot;

import java.util.ArrayDeque;
import java.util.Deque;

import dev.moka.apothicworldtiers.tier.TierManager;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Thread-local stack carrying "whose world tier applies to this loot roll".
 * Mixins push a tier around Apotheosis loot-generation entry points that know
 * the player (or position), and the {@code LootRarity.random} mixin reads it.
 * Loot rolls outside any pushed context keep Apotheosis' original behaviour.
 */
public final class LootTierContext {

    private static final ThreadLocal<Deque<WorldTier>> STACK =
            ThreadLocal.withInitial(ArrayDeque::new);

    private LootTierContext() {
    }

    public static void push(WorldTier tier) {
        STACK.get().push(tier == null ? WorldTier.HAVEN : tier);
    }

    public static void pushPlayer(Player player) {
        push(player == null ? WorldTier.HAVEN : TierManager.currentTier(player));
    }

    /** Pushes the tier of the player responsible for this loot context, if any. */
    public static void pushContext(LootContext ctx) {
        Player player = findPlayer(ctx);
        if (player != null) {
            pushPlayer(player);
            return;
        }
        Vec3 origin = ctx.getParamOrNull(LootContextParams.ORIGIN);
        if (origin != null) {
            push(TierManager.nearestPlayerTier(ctx.getLevel(),
                    origin.x, origin.y, origin.z, 128));
        } else {
            push(WorldTier.HAVEN);
        }
    }

    public static void pushNear(Level level, Entity entity) {
        push(TierManager.nearestPlayerTier(level,
                entity.getX(), entity.getY(), entity.getZ(), 128));
    }

    public static void pop() {
        Deque<WorldTier> stack = STACK.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
    }

    /** Current tier for a loot roll, or {@code null} outside any pushed context. */
    public static WorldTier current() {
        Deque<WorldTier> stack = STACK.get();
        return stack.isEmpty() ? null : stack.peek();
    }

    private static Player findPlayer(LootContext ctx) {
        if (ctx.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player p) {
            return p;
        }
        if (ctx.getParamOrNull(LootContextParams.DIRECT_KILLER_ENTITY) instanceof Player p) {
            return p;
        }
        if (ctx.getParamOrNull(LootContextParams.KILLER_ENTITY) instanceof Player p) {
            return p;
        }
        return ctx.getParamOrNull(LootContextParams.LAST_DAMAGE_PLAYER);
    }
}
