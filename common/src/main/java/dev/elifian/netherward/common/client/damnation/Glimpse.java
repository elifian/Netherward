package dev.elifian.netherward.common.client.damnation;

import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.vertex.VertexBuffer;
import dev.elifian.netherward.common.damnation.RiftGlimpse;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** The world on the other side of a rift laid over this one: its ground as a texture for the spread and what stands on it as a relief mesh. Owns both GL objects. */
final class Glimpse {
    private final BlockPos origin;
    private final int fogColor;
    private final int surface;
    private final Optional<VertexBuffer> relief;

    Glimpse(ClientLevel world, Vec3 root, RiftGlimpse glimpse) {
        this.origin = BlockPos.containing(root).offset(-RiftGlimpse.CENTER_XZ, -RiftGlimpse.CENTER_Y, -RiftGlimpse.CENTER_XZ);
        this.fogColor = glimpse.fogColor();
        BlockState[] states = new BlockState[RiftGlimpse.VOLUME];
        for (int i = 0; i < RiftGlimpse.VOLUME; i++) states[i] = Block.stateById(glimpse.states()[i]);
        Biome biome = world.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(glimpse.biome());
        GlimpseLevel ground = new GlimpseLevel(states, biome, world, this.origin);
        this.surface = GlimpseSurface.upload(ground);
        this.relief = GlimpseRelief.build(ground);
    }

    BlockPos origin() {
        return this.origin;
    }

    int fogColor() {
        return this.fogColor;
    }

    int surface() {
        return this.surface;
    }

    Optional<VertexBuffer> relief() {
        return this.relief;
    }

    void close() {
        TextureUtil.releaseTextureId(this.surface);
        this.relief.ifPresent(VertexBuffer::close);
    }
}
