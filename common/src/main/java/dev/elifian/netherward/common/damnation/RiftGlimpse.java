package dev.elifian.netherward.common.damnation;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** One section of the world on the other side of a rift, so the rift can show it before the body crosses. */
public record RiftGlimpse(ResourceKey<Biome> biome, int fogColor, int[] states) {
    public static final int SIZE = 16;
    public static final int VOLUME = SIZE * SIZE * SIZE;
    /** Section coordinates of the block the body stands in: more room above than below. */
    public static final int CENTER_XZ = 8;
    public static final int CENTER_Y = 6;

    public static int index(int x, int y, int z) {
        return (y * SIZE + z) * SIZE + x;
    }

    static RiftGlimpse capture(ServerLevel level, BlockPos feet) {
        int[] states = new int[VOLUME];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = 0; y < SIZE; y++) {
            for (int z = 0; z < SIZE; z++) {
                for (int x = 0; x < SIZE; x++) {
                    pos.set(feet.getX() + x - CENTER_XZ, feet.getY() + y - CENTER_Y, feet.getZ() + z - CENTER_XZ);
                    states[index(x, y, z)] = Block.getId(level.getBlockState(pos));
                }
            }
        }
        Holder<Biome> biome = level.getBiome(feet);
        return new RiftGlimpse(biome.unwrapKey().orElseThrow(), biome.value().getFogColor(), states);
    }

    public static RiftGlimpse read(FriendlyByteBuf buffer) {
        ResourceKey<Biome> biome = buffer.readResourceKey(Registries.BIOME);
        int fogColor = buffer.readInt();
        int[] palette = buffer.readVarIntArray();
        int[] states = new int[VOLUME];
        for (int i = 0; i < VOLUME; i++) states[i] = palette[buffer.readVarInt()];
        return new RiftGlimpse(biome, fogColor, states);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceKey(this.biome);
        buffer.writeInt(this.fogColor);
        Int2IntOpenHashMap slots = new Int2IntOpenHashMap();
        IntArrayList palette = new IntArrayList();
        int[] indices = new int[VOLUME];
        for (int i = 0; i < VOLUME; i++) indices[i] = slots.computeIfAbsent(this.states[i], state -> slot(palette, state));
        buffer.writeVarIntArray(palette.toIntArray());
        for (int index : indices) buffer.writeVarInt(index);
    }

    private static int slot(IntArrayList palette, int state) {
        palette.add(state);
        return palette.size() - 1;
    }
}
