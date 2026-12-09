package dev.elifian.netherward.fabric;

import dev.elifian.netherward.common.platform.services.AccessoryHelper;
import dev.elifian.netherward.fabric.compat.accessories.AccessoriesBridge;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public final class FabricAccessoryHelper implements AccessoryHelper {
    private static final boolean ACCESSORIES = FabricLoader.getInstance().isModLoaded("accessories");

    @Override
    public boolean hasCompass(Player player) {
        return ACCESSORIES && AccessoriesBridge.hasCompass(player);
    }

    @Override
    public void updateCompasses(Player player, Predicate<ItemStack> update) {
        if (ACCESSORIES) AccessoriesBridge.updateCompasses(player, update);
    }
}
