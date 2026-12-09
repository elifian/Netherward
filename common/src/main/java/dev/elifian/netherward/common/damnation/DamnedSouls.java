package dev.elifian.netherward.common.damnation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Players held in the Nether by a compass, with the place each was taken from. */
final class DamnedSouls extends SavedData {
    private static final String NAME = "netherward_damned_souls";
    private static final Codec<Map<UUID, Soul>> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Soul.CODEC);
    // Vanilla dereferences the fixer type unconditionally; command storage holds arbitrary tags, so its fixers leave this one alone.
    private static final Factory<DamnedSouls> FACTORY = new Factory<>(DamnedSouls::new, DamnedSouls::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<UUID, Soul> souls = new HashMap<>();

    static DamnedSouls get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    Soul get(UUID player) {
        return this.souls.get(player);
    }

    void put(UUID player, Soul soul) {
        this.souls.put(player, soul);
        this.setDirty();
    }

    Map<UUID, Soul> all() {
        return Collections.unmodifiableMap(this.souls);
    }

    void remove(UUID player) {
        if (this.souls.remove(player) != null) this.setDirty();
    }

    private static DamnedSouls load(CompoundTag tag, HolderLookup.Provider registries) {
        DamnedSouls souls = new DamnedSouls();
        CODEC.parse(NbtOps.INSTANCE, tag.get("souls")).ifSuccess(souls.souls::putAll);
        return souls;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CODEC.encodeStart(NbtOps.INSTANCE, this.souls).ifSuccess(souls -> tag.put("souls", souls));
        return tag;
    }

    record Soul(UUID token, ResourceKey<Level> dimension, Vec3 pos, float yRot, float xRot, float fallDistance, boolean returning) {
        static final Codec<Soul> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("token").forGetter(Soul::token),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Soul::dimension),
                Vec3.CODEC.fieldOf("pos").forGetter(Soul::pos),
                Codec.FLOAT.fieldOf("y_rot").forGetter(Soul::yRot),
                Codec.FLOAT.fieldOf("x_rot").forGetter(Soul::xRot),
                Codec.FLOAT.fieldOf("fall_distance").forGetter(Soul::fallDistance),
                Codec.BOOL.fieldOf("returning").forGetter(Soul::returning)
        ).apply(instance, Soul::new));

        Soul released() {
            return new Soul(this.token, this.dimension, this.pos, this.yRot, this.xRot, this.fallDistance, true);
        }
    }
}
