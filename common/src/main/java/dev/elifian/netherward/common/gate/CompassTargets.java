package dev.elifian.netherward.common.gate;

import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.init.NetherwardItems;
import dev.elifian.netherward.common.item.InfernalCompassItem;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public final class CompassTargets {
    private static final Set<UUID> ARRIVING_BY_PORTAL = new HashSet<>();

    private CompassTargets() {
    }

    public static void depart(ServerPlayer player, ResourceKey<Level> origin, BlockPos portal) {
        if (!origin.equals(Level.NETHER)) {
            if (portal != null) ARRIVING_BY_PORTAL.add(player.getUUID());
            return;
        }
        if (!NetherwardServerConfig.trackLastPortal()) clear(player);
        else if (portal != null) bind(player, portal);
    }

    public static void arrive(ServerPlayer player) {
        if (!ARRIVING_BY_PORTAL.remove(player.getUUID()) || !player.level().dimension().equals(Level.NETHER)) return;
        if (NetherwardServerConfig.trackLastPortal()) bind(player, player.blockPosition());
        else clear(player);
    }

    public static boolean carriesCompass(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        return inventory.contains(stack -> stack.is(NetherwardItems.INFERNAL_COMPASS.get())) || Services.ACCESSORIES.hasCompass(player);
    }

    public static void clear(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) clear(player);
    }

    public static void clear(ServerPlayer player) {
        update(player, InfernalCompassItem::clearTarget);
    }

    private static void bind(ServerPlayer player, BlockPos portal) {
        update(player, stack -> {
            InfernalCompassItem.bindTarget(stack, portal);
            return true;
        });
    }

    private static void update(ServerPlayer player, Predicate<ItemStack> update) {
        Inventory inventory = player.getInventory();
        for (List<ItemStack> stacks : List.of(inventory.items, inventory.armor, inventory.offhand)) {
            for (ItemStack stack : stacks) {
                if (stack.getItem() instanceof InfernalCompassItem) update.test(stack);
            }
        }
        Services.ACCESSORIES.updateCompasses(player, update);
    }
}
