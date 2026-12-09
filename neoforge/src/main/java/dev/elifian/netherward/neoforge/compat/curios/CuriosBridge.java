package dev.elifian.netherward.neoforge.compat.curios;

import dev.elifian.netherward.common.init.NetherwardItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.function.Predicate;

public final class CuriosBridge {
    private CuriosBridge() {
    }

    public static boolean hasCompass(Player player) {
        return CuriosApi.getCuriosInventory(player).map(handler -> handler.isEquipped(NetherwardItems.INFERNAL_COMPASS.get())).orElse(false);
    }

    public static void updateCompasses(Player player, Predicate<ItemStack> update) {
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> update(handler, update));
    }

    private static void update(ICuriosItemHandler handler, Predicate<ItemStack> update) {
        for (SlotResult result : handler.findCurios(NetherwardItems.INFERNAL_COMPASS.get())) {
            ItemStack stack = result.stack();
            if (update.test(stack)) handler.setEquippedCurio(result.slotContext().identifier(), result.slotContext().index(), stack);
        }
    }
}
