package dev.moka.apothicworldtiers.command;

import java.util.Arrays;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import dev.moka.apothicworldtiers.ApothicWorldTiers;
import dev.moka.apothicworldtiers.capability.TierCapability;
import dev.moka.apothicworldtiers.capability.TierData;
import dev.moka.apothicworldtiers.tier.TierManager;
import dev.moka.apothicworldtiers.tier.WorldTier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ApothicWorldTiers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorldTierCommand {

    private static final SuggestionProvider<CommandSourceStack> TIER_SUGGESTIONS =
            (ctx, builder) -> SharedSuggestionProvider.suggest(
                    Arrays.stream(WorldTier.values()).map(WorldTier::id), builder);

    private static final SuggestionProvider<CommandSourceStack> TIER_OR_ALL_SUGGESTIONS =
            (ctx, builder) -> SharedSuggestionProvider.suggest(
                    java.util.stream.Stream.concat(
                            Arrays.stream(WorldTier.values()).map(WorldTier::id),
                            java.util.stream.Stream.of("all")),
                    builder);

    private WorldTierCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("worldtier")
                .then(Commands.literal("get")
                        .executes(ctx -> get(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> get(ctx,
                                        EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("tier", StringArgumentType.word())
                                .suggests(TIER_SUGGESTIONS)
                                .executes(ctx -> set(ctx, ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> set(ctx,
                                                EntityArgument.getPlayer(ctx, "player"))))))
                .then(Commands.literal("unlock")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("tier", StringArgumentType.word())
                                .suggests(TIER_OR_ALL_SUGGESTIONS)
                                .executes(ctx -> unlock(ctx, ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> unlock(ctx,
                                                EntityArgument.getPlayer(ctx, "player")))))));
    }

    private static int get(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        TierData data = TierCapability.getOrDefault(target);
        StringBuilder unlocked = new StringBuilder();
        for (WorldTier tier : WorldTier.values()) {
            if (data.isUnlocked(tier)) {
                if (unlocked.length() > 0) {
                    unlocked.append(", ");
                }
                unlocked.append(tier.id());
            }
        }
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "command.apothic_world_tiers.get",
                target.getDisplayName(),
                Component.translatable(data.current().translationKey()),
                unlocked.toString()), false);
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> ctx, ServerPlayer target)
            throws CommandSyntaxException {
        WorldTier tier = parseTier(ctx);
        if (tier == null) {
            return 0;
        }
        // Admin set also unlocks, so the state stays consistent.
        TierManager.unlock(target, tier, false);
        TierManager.trySetTier(target, tier, false);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "command.apothic_world_tiers.set",
                target.getDisplayName(),
                Component.translatable(tier.translationKey())), true);
        return 1;
    }

    private static int unlock(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        String raw = StringArgumentType.getString(ctx, "tier");
        if (raw.equalsIgnoreCase("all")) {
            for (WorldTier tier : WorldTier.values()) {
                TierManager.unlock(target, tier, false);
            }
            TierManager.sync(target);
            ctx.getSource().sendSuccess(() -> Component.translatable(
                    "command.apothic_world_tiers.unlock_all",
                    target.getDisplayName()), true);
            return 1;
        }
        WorldTier tier = WorldTier.byId(raw);
        if (tier == null) {
            ctx.getSource().sendFailure(Component.translatable(
                    "command.apothic_world_tiers.unknown_tier", raw));
            return 0;
        }
        TierManager.unlock(target, tier, false);
        TierManager.sync(target);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "command.apothic_world_tiers.unlock",
                target.getDisplayName(),
                Component.translatable(tier.translationKey())), true);
        return 1;
    }

    private static WorldTier parseTier(CommandContext<CommandSourceStack> ctx) {
        String raw = StringArgumentType.getString(ctx, "tier");
        WorldTier tier = WorldTier.byId(raw);
        if (tier == null) {
            ctx.getSource().sendFailure(Component.translatable(
                    "command.apothic_world_tiers.unknown_tier", raw));
        }
        return tier;
    }
}
