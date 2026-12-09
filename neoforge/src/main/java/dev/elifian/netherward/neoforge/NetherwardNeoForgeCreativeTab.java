package dev.elifian.netherward.neoforge;

import dev.elifian.netherward.common.init.NetherwardItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.function.Supplier;

public final class NetherwardNeoForgeCreativeTab {
    private NetherwardNeoForgeCreativeTab() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.register(NetherwardNeoForgeCreativeTab.class);
    }

    @SubscribeEvent
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.insertAfter(new ItemStack(Items.RECOVERY_COMPASS), new ItemStack(NetherwardItems.INFERNAL_COMPASS.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        } else if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
            ItemStack anchor = new ItemStack(Items.NETHER_STAR);
            for (Supplier<Item> part : NetherwardItems.PARTS) {
                ItemStack stack = new ItemStack(part.get());
                event.insertAfter(anchor, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                anchor = stack;
            }
        }
    }
}