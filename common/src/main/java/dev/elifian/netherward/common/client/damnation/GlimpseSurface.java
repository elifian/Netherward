package dev.elifian.netherward.common.client.damnation;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import dev.elifian.netherward.common.damnation.RiftGlimpse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.util.List;

/** Float texture of the ground the spread shader marches through, column {@code x + z * SIZE}, row {@code y + slot * SIZE}; slots are the sprites of {@link #FACES}, then their tints with light emission in alpha. Empty cells stay zero. */
final class GlimpseSurface {
    private static final Direction[] FACES = {Direction.UP, Direction.DOWN, Direction.NORTH};
    private static final int WIDTH = RiftGlimpse.SIZE * RiftGlimpse.SIZE;
    private static final int HEIGHT = RiftGlimpse.SIZE * FACES.length * 2;
    private static final long MODEL_SEED = 42L;

    private GlimpseSurface() {
    }

    /** The texture id; the caller releases it. */
    static int upload(GlimpseLevel level) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockRenderDispatcher blocks = minecraft.getBlockRenderer();
        BlockColors colors = minecraft.getBlockColors();
        RandomSource random = RandomSource.create();
        FloatBuffer data = MemoryUtil.memCallocFloat(WIDTH * HEIGHT * 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = 0; y < RiftGlimpse.CENTER_Y; y++) {
            for (int z = 0; z < RiftGlimpse.SIZE; z++) {
                for (int x = 0; x < RiftGlimpse.SIZE; x++) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!ground(level, pos, state)) continue;
                    BakedModel model = blocks.getBlockModel(state);
                    for (int slot = 0; slot < FACES.length; slot++) {
                        random.setSeed(MODEL_SEED);
                        List<BakedQuad> quads = model.getQuads(state, FACES[slot], random);
                        if (quads.isEmpty()) quads = model.getQuads(state, null, random);
                        BakedQuad quad = quads.isEmpty() ? null : quads.getFirst();
                        TextureAtlasSprite sprite = quad != null ? quad.getSprite() : model.getParticleIcon();
                        int tint = quad == null || quad.isTinted() ? colors.getColor(state, level, pos, quad != null ? quad.getTintIndex() : 0) : 0xFFFFFF;
                        put(data, x, y, z, slot, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1());
                        put(data, x, y, z, slot + FACES.length, (tint >> 16 & 255) / 255.0F, (tint >> 8 & 255) / 255.0F, (tint & 255) / 255.0F, state.getLightEmission() / 15.0F);
                    }
                }
            }
        }
        int texture = TextureUtil.generateTextureId();
        GlStateManager._bindTexture(texture);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA32F, WIDTH, HEIGHT, 0, GL11.GL_RGBA, GL11.GL_FLOAT, data);
        MemoryUtil.memFree(data);
        return texture;
    }

    /** Plants and other blocks without a body are no ground, their sprites are mostly holes; nor are trees, which stand on the ground rather than make it. */
    private static boolean ground(GlimpseLevel level, BlockPos pos, BlockState state) {
        return !tree(state) && (!state.getFluidState().isEmpty() || !state.getCollisionShape(level, pos).isEmpty());
    }

    static boolean tree(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.WART_BLOCKS);
    }

    private static void put(FloatBuffer data, int x, int y, int z, int slot, float r, float g, float b, float a) {
        int offset = ((y + slot * RiftGlimpse.SIZE) * WIDTH + x + z * RiftGlimpse.SIZE) * 4;
        data.put(offset, r).put(offset + 1, g).put(offset + 2, b).put(offset + 3, a);
    }
}
