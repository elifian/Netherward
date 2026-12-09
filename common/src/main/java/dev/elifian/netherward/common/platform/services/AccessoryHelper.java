package dev.elifian.netherward.common.platform.services;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public interface AccessoryHelper {
    boolean hasCompass(Player player);

    void updateCompasses(Player player, Predicate<ItemStack> update);
}
