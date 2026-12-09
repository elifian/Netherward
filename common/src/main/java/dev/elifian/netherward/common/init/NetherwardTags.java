package dev.elifian.netherward.common.init;

import dev.elifian.netherward.common.Netherward;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class NetherwardTags {
    public static final TagKey<Item> EXPLOSION_RESISTANT = TagKey.create(Registries.ITEM, Netherward.id("explosion_resistant"));

    private NetherwardTags() {
    }
}
