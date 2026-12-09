package dev.elifian.netherward.common.damnation;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.elifian.netherward.common.damnation.DamnedSouls.Soul;
import dev.elifian.netherward.common.item.InfernalCompassItem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** {@code /netherward} (alias {@code /nw}) for operators: send, return and list souls, reset compass recovery. */
public final class DamnationCommands {
    private DamnationCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> root = dispatcher.register(Commands.literal("netherward")
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("damn")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> damn(context.getSource(), EntityArgument.getPlayers(context, "targets")))))
                .then(Commands.literal("recall")
                        .then(Commands.argument("players", GameProfileArgument.gameProfile())
                                .executes(context -> recall(context.getSource(), GameProfileArgument.getGameProfiles(context, "players")))))
                .then(Commands.literal("cooldown")
                        .then(Commands.literal("reset")
                                .executes(context -> resetCooldown(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> resetCooldown(context.getSource(), EntityArgument.getPlayers(context, "targets"))))))
                .then(Commands.literal("souls")
                        .executes(context -> listSouls(context.getSource()))));
        dispatcher.register(Commands.literal("nw").requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS)).redirect(root));
    }

    /** Ignores the damnation switch and needs no compass; such a soul leaves through {@code recall} or death. */
    private static int damn(CommandSourceStack source, Collection<ServerPlayer> targets) {
        int taken = 0;
        for (ServerPlayer victim : targets) {
            String refusal = Damnations.refusal(victim);
            if (refusal != null) {
                source.sendFailure(Component.translatable("commands.netherward.damn.refused", victim.getDisplayName(), Component.translatable(Damnations.NOTICE_PREFIX + refusal)));
                continue;
            }
            Damnations.damn(victim);
            taken++;
            source.sendSuccess(() -> Component.translatable("commands.netherward.damn.success", victim.getDisplayName()), true);
        }
        return taken;
    }

    private static int recall(CommandSourceStack source, Collection<GameProfile> profiles) {
        int returned = 0;
        for (GameProfile profile : profiles) {
            if (Damnations.summon(source.getServer(), profile.getId())) {
                returned++;
                source.sendSuccess(() -> Component.translatable("commands.netherward.recall.success", profile.getName()), true);
            } else {
                source.sendFailure(Component.translatable("commands.netherward.recall.not_held", profile.getName()));
            }
        }
        return returned;
    }

    private static int resetCooldown(CommandSourceStack source, Collection<ServerPlayer> targets) {
        int reset = 0;
        for (ServerPlayer target : targets) {
            Inventory inventory = target.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                if (inventory.getItem(slot).getItem() instanceof InfernalCompassItem && InfernalCompassItem.recover(inventory.getItem(slot))) reset++;
            }
        }
        int compasses = reset;
        source.sendSuccess(() -> Component.translatable("commands.netherward.cooldown.reset", compasses), true);
        return reset;
    }

    private static int listSouls(CommandSourceStack source) {
        Map<UUID, Soul> souls = DamnedSouls.get(source.getServer()).all();
        if (souls.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.netherward.souls.empty"), false);
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("commands.netherward.souls.header", souls.size()), false);
        souls.forEach((player, soul) -> source.sendSuccess(() -> describe(source.getServer(), player, soul), false));
        return souls.size();
    }

    private static Component describe(MinecraftServer server, UUID player, Soul soul) {
        String name = server.getProfileCache().get(player).map(GameProfile::getName).orElse(player.toString());
        BlockPos pos = BlockPos.containing(soul.pos());
        String key = soul.returning() ? "commands.netherward.souls.returning" : "commands.netherward.souls.held";
        return Component.translatable(key, name, soul.dimension().location().toString(), pos.getX() + " " + pos.getY() + " " + pos.getZ());
    }
}
