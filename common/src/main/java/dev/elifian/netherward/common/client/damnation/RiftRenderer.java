package dev.elifian.netherward.common.client.damnation;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.elifian.netherward.common.client.render.CoreShader;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/** Draws rifts after solid terrain and before entities. An invisible depth-only block under each rift hides the sunken part of the body from every side, even over glass, water or open air. */
public final class RiftRenderer {
    private static final float HALF_SIZE = Rifts.RADIUS * 2.0F;
    private static final float LIFT = 0.015F;
    private static final float HOLLOW_HALF_WIDTH = 0.55F;
    private static final float HOLLOW_DEPTH = 2.3F;
    /** Keeps the hollow top under the rift disk: at equal depth the two quads z-fight and tear holes in the disk. */
    private static final float HOLLOW_SINK = 0.02F;

    private RiftRenderer() {
    }

    public static void render(Matrix4f modelView, Matrix4f projection, Camera camera, float partialTick) {
        ShaderInstance shader = CoreShader.HELL_RIFT.get();
        ClientLevel level = Minecraft.getInstance().level;
        if (shader == null || level == null || Rifts.all().isEmpty()) return;
        HellSpreadRenderer.render(modelView, projection, camera, partialTick);
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(modelView);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.enableDepthTest();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0F, -10.0F);
        Vec3 eye = camera.getPosition();
        for (Rifts.Rift rift : Rifts.all()) {
            float open = rift.open(partialTick);
            if (rift.level() != level || open <= 0.0F) continue;
            Vec3 center = rift.root().subtract(eye);
            shader.safeGetUniform("Time").set(rift.seconds(partialTick));
            shader.safeGetUniform("Open").set(open);
            shader.safeGetUniform("Radius").set(Rifts.RADIUS / HALF_SIZE);
            shader.safeGetUniform("Seed").set(rift.seed());
            shader.safeGetUniform("Pass").set(0.0F);
            RenderSystem.setShader(() -> shader);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            draw(center);
            if (rift.moving()) hollow(center);
            shader.safeGetUniform("Pass").set(1.0F);
            RenderSystem.setShader(() -> shader);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            draw(center);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.polygonOffset(0.0F, 0.0F);
        RenderSystem.disablePolygonOffset();
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
    }

    /** Depth-only box with outward faces culled from inside, so a camera below the rift is not blinded. */
    private static void hollow(Vec3 center) {
        float x0 = (float) center.x - HOLLOW_HALF_WIDTH;
        float x1 = (float) center.x + HOLLOW_HALF_WIDTH;
        float y0 = (float) center.y + LIFT - HOLLOW_DEPTH;
        float y1 = (float) center.y + LIFT - HOLLOW_SINK;
        float z0 = (float) center.z - HOLLOW_HALF_WIDTH;
        float z1 = (float) center.z + HOLLOW_HALF_WIDTH;
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.colorMask(false, false, false, false);
        BufferBuilder box = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        box.addVertex(x0, y1, z0).addVertex(x0, y1, z1).addVertex(x1, y1, z1).addVertex(x1, y1, z0);
        box.addVertex(x0, y0, z0).addVertex(x1, y0, z0).addVertex(x1, y0, z1).addVertex(x0, y0, z1);
        box.addVertex(x0, y0, z0).addVertex(x0, y1, z0).addVertex(x1, y1, z0).addVertex(x1, y0, z0);
        box.addVertex(x0, y0, z1).addVertex(x1, y0, z1).addVertex(x1, y1, z1).addVertex(x0, y1, z1);
        box.addVertex(x0, y0, z0).addVertex(x0, y0, z1).addVertex(x0, y1, z1).addVertex(x0, y1, z0);
        box.addVertex(x1, y0, z0).addVertex(x1, y1, z0).addVertex(x1, y1, z1).addVertex(x1, y0, z1);
        BufferUploader.drawWithShader(box.buildOrThrow());
        RenderSystem.colorMask(true, true, true, true);
    }

    /** Drawn from both sides: seen from below, an open-air rift hides the half of the body still above it. */
    private static void draw(Vec3 center) {
        float x = (float) center.x;
        float y = (float) center.y + LIFT;
        float z = (float) center.z;
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(x - HALF_SIZE, y, z - HALF_SIZE).setUv(-1.0F, -1.0F);
        quad.addVertex(x - HALF_SIZE, y, z + HALF_SIZE).setUv(-1.0F, 1.0F);
        quad.addVertex(x + HALF_SIZE, y, z + HALF_SIZE).setUv(1.0F, 1.0F);
        quad.addVertex(x + HALF_SIZE, y, z - HALF_SIZE).setUv(1.0F, -1.0F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }
}
