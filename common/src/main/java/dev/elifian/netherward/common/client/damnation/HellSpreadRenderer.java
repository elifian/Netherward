package dev.elifian.netherward.common.client.damnation;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.elifian.netherward.common.client.render.CoreShader;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Replaces this world's ground with the glimpsed one around a rift and lets what stands on it rise. Runs before entities and translucent blocks, which stay on top. */
final class HellSpreadRenderer {
    private static final float MAX_RADIUS = 4.5F;
    /** Block coordinates go to the shaders modulo this, keeping them exact in floats far from the origin. */
    private static final int WRAP = 1024;

    private static final Matrix4f VIEW_PROJ = new Matrix4f();
    private static final Matrix4f INVERSE_VIEW_PROJ = new Matrix4f();

    private static TextureTarget terrain;

    private HellSpreadRenderer() {
    }

    static void render(Matrix4f modelView, Matrix4f projection, Camera camera, float partialTick) {
        ShaderInstance spread = CoreShader.HELL_SPREAD.get();
        ShaderInstance relief = CoreShader.HELL_RELIEF.get();
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (spread == null || relief == null || level == null) return;
        if (!anySpreading(level, partialTick)) return;
        Vec3 eye = camera.getPosition();
        copyTerrain(minecraft.getMainRenderTarget());
        prepareSpread(spread, minecraft, modelView, projection);
        for (Rifts.Rift rift : Rifts.all()) {
            if (spreading(rift, level, partialTick)) drawSpread(spread, rift, eye, partialTick);
        }
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableCull();
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        minecraft.gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0F, -4.0F);
        for (Rifts.Rift rift : Rifts.all()) {
            if (spreading(rift, level, partialTick)) drawRelief(relief, rift, modelView, projection, eye, partialTick);
        }
        RenderSystem.polygonOffset(0.0F, 0.0F);
        RenderSystem.disablePolygonOffset();
        minecraft.gameRenderer.lightTexture().turnOffLightLayer();
        VertexBuffer.unbind();
    }

    private static boolean anySpreading(ClientLevel level, float partialTick) {
        for (Rifts.Rift rift : Rifts.all()) {
            if (spreading(rift, level, partialTick)) return true;
        }
        return false;
    }

    private static boolean spreading(Rifts.Rift rift, ClientLevel level, float partialTick) {
        return rift.level() == level && rift.spread(partialTick) > 0.0F && rift.glimpse().isPresent();
    }

    private static void copyTerrain(RenderTarget main) {
        if (terrain == null) terrain = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        else if (terrain.width != main.width || terrain.height != main.height) terrain.resize(main.width, main.height, Minecraft.ON_OSX);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, terrain.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(true);
    }

    private static void prepareSpread(ShaderInstance shader, Minecraft minecraft, Matrix4f modelView, Matrix4f projection) {
        shader.setSampler("DiffuseSampler", terrain.getColorTextureId());
        shader.setSampler("DepthSampler", terrain.getDepthTextureId());
        shader.setSampler("Sampler0", minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
        shader.safeGetUniform("ViewProj").set(projection.mul(modelView, VIEW_PROJ));
        shader.safeGetUniform("InvViewProj").set(VIEW_PROJ.invert(INVERSE_VIEW_PROJ));
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void drawSpread(ShaderInstance shader, Rifts.Rift rift, Vec3 eye, float partialTick) {
        Glimpse glimpse = rift.glimpse().orElseThrow();
        mask(shader, rift, eye, partialTick);
        BlockPos origin = glimpse.origin();
        shader.setSampler("GlimpseData", glimpse.surface());
        shader.safeGetUniform("GlimpseOrigin").set((float) Math.floorMod(origin.getX(), WRAP), (float) Math.floorMod(origin.getY(), WRAP), (float) Math.floorMod(origin.getZ(), WRAP));
        int fog = glimpse.fogColor();
        shader.safeGetUniform("VoidColor").set((fog >> 16 & 255) / 255.0F, (fog >> 8 & 255) / 255.0F, (fog & 255) / 255.0F);
        RenderSystem.setShader(() -> shader);
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
        quad.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F);
        quad.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
        quad.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }

    private static void drawRelief(ShaderInstance shader, Rifts.Rift rift, Matrix4f modelView, Matrix4f projection, Vec3 eye, float partialTick) {
        Glimpse glimpse = rift.glimpse().orElseThrow();
        if (glimpse.relief().isEmpty()) return;
        mask(shader, rift, eye, partialTick);
        BlockPos origin = glimpse.origin();
        shader.safeGetUniform("ReliefOffset").set((float) (origin.getX() - eye.x), (float) (origin.getY() - eye.y), (float) (origin.getZ() - eye.z));
        VertexBuffer relief = glimpse.relief().get();
        relief.bind();
        relief.drawWithShader(modelView, projection, shader);
    }

    /** Uniforms of hell_mask.glsl, which both passes share so the relief rises where the ground has turned. */
    private static void mask(ShaderInstance shader, Rifts.Rift rift, Vec3 eye, float partialTick) {
        int blockX = Mth.floor(eye.x);
        int blockY = Mth.floor(eye.y);
        int blockZ = Mth.floor(eye.z);
        shader.safeGetUniform("CameraBlock").set((float) Math.floorMod(blockX, WRAP), (float) Math.floorMod(blockY, WRAP), (float) Math.floorMod(blockZ, WRAP));
        shader.safeGetUniform("CameraFract").set((float) (eye.x - blockX), (float) (eye.y - blockY), (float) (eye.z - blockZ));
        Vec3 rootRel = rift.root().subtract(eye);
        shader.safeGetUniform("RootRel").set((float) rootRel.x, (float) rootRel.y, (float) rootRel.z);
        shader.safeGetUniform("Radius").set(rift.spread(partialTick) * MAX_RADIUS);
        shader.safeGetUniform("Time").set(rift.seconds(partialTick));
        shader.safeGetUniform("Seed").set(rift.seed());
    }
}
