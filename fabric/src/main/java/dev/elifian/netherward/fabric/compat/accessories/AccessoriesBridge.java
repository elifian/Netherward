package dev.elifian.netherward.fabric.compat.accessories;

import dev.elifian.netherward.common.init.NetherwardItems;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public final class AccessoriesBridge {
    private AccessoriesBridge() {
    }

    public static boolean hasCompass(Player player) {
        return AccessoriesCapability.getOptionally(player).map(capability -> capability.isEquipped(NetherwardItems.INFERNAL_COMPASS.get())).orElse(false);
    }

    public static void updateCompasses(Player player, Predicate<ItemStack> update) {
        AccessoriesCapability.getOptionally(player).ifPresent(capability -> update(capability, update));
    }

    private static void update(AccessoriesCapability capability, Predicate<ItemStack> update) {
        for (SlotEntryReference entry : capability.getEquipped(NetherwardItems.INFERNAL_COMPASS.get())) {
            ItemStack stack = entry.stack();
            if (update.test(stack)) entry.reference().setStack(stack);
        }
    }
}
