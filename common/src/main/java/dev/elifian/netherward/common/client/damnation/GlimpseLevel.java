package dev.elifian.netherward.common.client.damnation;

import dev.elifian.netherward.common.damnation.RiftGlimpse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

/** The glimpsed section in section coordinates, air outside it; light comes from the world it is shown in, {@code origin} being that world's position of its corner. */
final class GlimpseLevel implements BlockAndTintGetter {
    private final BlockState[] states;
    private final Biome biome;
    private final BlockAndTintGetter world;
    private final BlockPos origin;

    GlimpseLevel(BlockState[] states, Biome biome, BlockAndTintGetter world, BlockPos origin) {
        this.states = states;
        this.biome = biome;
        this.world = world;
        this.origin = origin;
    }

    GlimpseLevel with(BlockState[] states) {
        return new GlimpseLevel(states, this.biome, this.world, this.origin);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return inside(pos) ? this.states[RiftGlimpse.index(pos.getX(), pos.getY(), pos.getZ())] : Blocks.AIR.defaultBlockState();
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        return this.world.getBrightness(layer, this.origin.offset(pos));
    }

    @Override
    public LevelLightEngine getLightEngine() {
        throw new UnsupportedOperationException("A rift glimpse takes its light from the world around it");
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        if (!shade) return 1.0F;
        return switch (direction) {
            case DOWN -> 0.5F;
            case UP -> 1.0F;
            case NORTH, SOUTH -> 0.8F;
            case WEST, EAST -> 0.6F;
        };
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver) {
        return resolver.getColor(this.biome, pos.getX(), pos.getZ());
    }

    @Override
    public int getHeight() {
        return RiftGlimpse.SIZE;
    }

    @Override
    public int getMinBuildHeight() {
        return 0;
    }

    private static boolean inside(BlockPos pos) {
        return pos.getX() >= 0 && pos.getX() < RiftGlimpse.SIZE && pos.getY() >= 0 && pos.getY() < RiftGlimpse.SIZE && pos.getZ() >= 0 && pos.getZ() < RiftGlimpse.SIZE;
    }
}
