package dev.elifian.netherward.common.loot;

import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.init.NetherwardItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class CompassPartLoot {
    private static final int PART_WEIGHT = 1;
    private static final int EMPTY_WEIGHT = 79;
    private static final Map<ResourceLocation, Supplier<Item>> PARTS = new HashMap<>();

    static {
        register(NetherwardItems.BLACK_RIM, List.of("buried_treasure", "underwater_ruin_big", "underwater_ruin_small"));
        register(NetherwardItems.BONE_NEEDLE, List.of("ancient_city", "ancient_city_ice_box"));
        register(NetherwardItems.BLOOD_STONE, List.of("trial_chambers/reward", "trial_chambers/reward_common", "trial_chambers/reward_rare", "trial_chambers/reward_unique", "trial_chambers/reward_ominous", "trial_chambers/reward_ominous_common", "trial_chambers/reward_ominous_rare", "trial_chambers/reward_ominous_unique"));
        register(NetherwardItems.SOUL_SEAL, List.of("jungle_temple", "desert_pyramid"));
    }

    private CompassPartLoot() {
    }

    public static LootPool.Builder pool(ResourceLocation table) {
        Supplier<Item> part = PARTS.get(table);
        if (part == null || !NetherwardServerConfig.lootParts()) return null;
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(part.get()).setWeight(PART_WEIGHT))
                .add(EmptyLootItem.emptyItem().setWeight(EMPTY_WEIGHT));
    }

    private static void register(Supplier<Item> part, List<String> tables) {
        for (String table : tables) PARTS.put(ResourceLocation.withDefaultNamespace("chests/" + table), part);
    }
}
