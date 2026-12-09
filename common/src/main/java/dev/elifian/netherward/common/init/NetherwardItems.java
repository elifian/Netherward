package dev.elifian.netherward.common.init;

import dev.elifian.netherward.common.item.InfernalCompassItem;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

public final class NetherwardItems {
    public static final Supplier<Item> INFERNAL_COMPASS = Services.REGISTRATION.registerItem("infernal_compass", () -> new InfernalCompassItem(new Item.Properties().stacksTo(1).fireResistant()));
    public static final Supplier<Item> BLACK_RIM = Services.REGISTRATION.registerItem("black_rim", () -> new Item(new Item.Properties().fireResistant()));
    public static final Supplier<Item> BONE_NEEDLE = Services.REGISTRATION.registerItem("bone_needle", () -> new Item(new Item.Properties().fireResistant()));
    public static final Supplier<Item> BLOOD_STONE = Services.REGISTRATION.registerItem("blood_stone", () -> new Item(new Item.Properties().fireResistant()));
    public static final Supplier<Item> SOUL_SEAL = Services.REGISTRATION.registerItem("soul_seal", () -> new Item(new Item.Properties().fireResistant()));

    public static final List<Supplier<Item>> PARTS = List.of(BLACK_RIM, BONE_NEEDLE, BLOOD_STONE, SOUL_SEAL);

    private NetherwardItems() {
    }

    public static void init() {
    }
}