package dev.elifian.netherward.common.client.damnation;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.elifian.netherward.common.damnation.RiftGlimpse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.Optional;

/** Mesh in section coordinates for the hell_relief shader. Its normals carry no direction: they hold the column of the block and the height of its stack in fifteenths, so every block of a column rises out of the ground together. */
final class GlimpseRelief {
    static final int HEIGHT = 4;
    private static final float ENCODING = 15.0F;

    private GlimpseRelief() {
    }

    static Optional<VertexBuffer> build(GlimpseLevel ground) {
        BlockState[] kept = new BlockState[RiftGlimpse.VOLUME];
        Arrays.fill(kept, Blocks.AIR.defaultBlockState());
        int[] stacks = new int[RiftGlimpse.SIZE * RiftGlimpse.SIZE];
        for (int z = 0; z < RiftGlimpse.SIZE; z++) {
            for (int x = 0; x < RiftGlimpse.SIZE; x++) stacks[x + z * RiftGlimpse.SIZE] = stack(ground, kept, x, z);
        }
        GlimpseLevel relief = ground.with(kept);
        BlockRenderDispatcher blocks = Minecraft.getInstance().getBlockRenderer();
        RandomSource random = RandomSource.create();
        PoseStack pose = new PoseStack();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        try (ByteBufferBuilder bytes = new ByteBufferBuilder(DefaultVertexFormat.BLOCK.getVertexSize() * 4 * 1024)) {
            ColumnConsumer consumer = new ColumnConsumer(new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK));
            for (int z = 0; z < RiftGlimpse.SIZE; z++) {
                for (int x = 0; x < RiftGlimpse.SIZE; x++) {
                    int stack = stacks[x + z * RiftGlimpse.SIZE];
                    consumer.column(x, z, stack);
                    for (int y = RiftGlimpse.CENTER_Y; y < RiftGlimpse.CENTER_Y + stack; y++) {
                        BlockState state = kept[RiftGlimpse.index(x, y, z)];
                        pos.set(x, y, z);
                        pose.pushPose();
                        pose.translate(x, y, z);
                        blocks.getModelRenderer().tesselateBlock(relief, blocks.getBlockModel(state), state, pos, pose, consumer, true, random, state.getSeed(pos), OverlayTexture.NO_OVERLAY);
                        pose.popPose();
                    }
                }
            }
            MeshData mesh = consumer.target.build();
            if (mesh == null) return Optional.empty();
            VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            buffer.bind();
            buffer.upload(mesh);
            VertexBuffer.unbind();
            return Optional.of(buffer);
        }
    }

    private static int stack(GlimpseLevel ground, BlockState[] kept, int x, int z) {
        for (int height = 0; height < HEIGHT; height++) {
            int y = RiftGlimpse.CENTER_Y + height;
            BlockState state = ground.getBlockState(new BlockPos(x, y, z));
            if (!rises(state)) return height;
            kept[RiftGlimpse.index(x, y, z)] = state;
        }
        return HEIGHT;
    }

    private static boolean rises(BlockState state) {
        return state.getRenderShape() == RenderShape.MODEL && state.getFluidState().isEmpty() && !GlimpseSurface.tree(state);
    }

    private static final class ColumnConsumer implements VertexConsumer {
        private final BufferBuilder target;
        private float x;
        private float z;
        private float stack;

        private ColumnConsumer(BufferBuilder target) {
            this.target = target;
        }

        private void column(int x, int z, int stack) {
            this.x = x / ENCODING;
            this.z = z / ENCODING;
            this.stack = stack / ENCODING;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.target.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.target.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.target.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.target.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.target.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.target.setNormal(this.x, this.z, this.stack);
            return this;
        }
    }
}
