package dev.elifian.netherward.neoforge;

import dev.elifian.netherward.common.platform.services.AccessoryHelper;
import dev.elifian.netherward.neoforge.compat.curios.CuriosBridge;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.function.Predicate;

public final class NeoForgeAccessoryHelper implements AccessoryHelper {
    @Override
    public boolean hasCompass(Player player) {
        return ModList.get().isLoaded("curios") && CuriosBridge.hasCompass(player);
    }

    @Override
    public void updateCompasses(Player player, Predicate<ItemStack> update) {
        if (ModList.get().isLoaded("curios")) CuriosBridge.updateCompasses(player, update);
    }
}
