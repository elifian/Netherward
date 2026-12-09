package dev.elifian.netherward.fabric;

import dev.elifian.netherward.common.init.NetherwardItems;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public final class NetherwardFabricCreativeTab {
    private NetherwardFabricCreativeTab() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.addAfter(Items.RECOVERY_COMPASS, new ItemStack(NetherwardItems.INFERNAL_COMPASS.get())));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            Item anchor = Items.NETHER_STAR;
            for (Supplier<Item> part : NetherwardItems.PARTS) {
                ItemStack stack = new ItemStack(part.get());
                entries.addAfter(anchor, stack);
                anchor = stack.getItem();
            }
        });
    }
}