package dev.elifian.netherward.common.client.compass;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.client.render.CoreShader;
import dev.elifian.netherward.common.client.tooltip.TooltipTarget;
import dev.elifian.netherward.common.config.NetherwardClientConfig;
import dev.elifian.netherward.common.item.InfernalCompassItem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;

public final class CompassTitleRenderer {
    private static final CoreShader SHADER = CoreShader.INFERNAL_COMPASS;
    private static final ResourceLocation RUNE_FONT = Netherward.id("mystery");
    private static final String CIPHER = "アイウエオカガキギクグケゲコゴサザセゼソゾタダツヅテデトドヌネハバパピフブプヘベペホボポムユヨリルロ";
    private static final float DURATION_SECONDS = 3.20F;
    private static final long RESELECT_GAP_MILLIS = 250L;
    private static final int PAD = 5;
    private static final int INK_THRESHOLD = 8;
    private static final int MAX_RUNES = 64;

    private static RenderTarget runeTarget;
    private static RenderTarget decodedTarget;
    private static int targetWidth;
    private static int targetHeight;
    private static int logicalWidth;
    private static int logicalHeight;
    private static int layerScale;
    private static String layerTitle = "";
    private static long layerSeed = Long.MIN_VALUE;
    private static ShaderInstance layerShader;
    private static ItemStack selected = ItemStack.EMPTY;
    private static long selectedAt;
    private static long selectedSeen;

    private CompassTitleRenderer() {
    }

    public static boolean renderTooltipTitle(Font font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffers) {
        ItemStack stack = TooltipTarget.get();
        if (!(stack.getItem() instanceof InfernalCompassItem) || !NetherwardClientConfig.runeTitle()) return false;
        long shownAt = TooltipTarget.shownAt();
        return render(stack, font, x, y, pose, buffers, elapsedSeconds(shownAt), shownAt, 1.0F);
    }

    public static boolean renderSelectedName(GuiGraphics graphics, Font font, ItemStack stack, Component text, int x, int y, int width, int color) {
        if (!(stack.getItem() instanceof InfernalCompassItem) || !NetherwardClientConfig.runeTitle()) return false;
        long now = Util.getMillis();
        if (!ItemStack.matches(stack, selected) || now - selectedSeen > RESELECT_GAP_MILLIS) {
            selected = stack.copy();
            selectedAt = now;
        }
        selectedSeen = now;
        float time = elapsedSeconds(selectedAt);
        if (time >= DURATION_SECONDS) return false;
        int background = Minecraft.getInstance().options.getBackgroundColor(0.0F);
        if (background != 0) graphics.fill(x - 2, y - 2, x + width + 2, y + font.lineHeight + 2, FastColor.ARGB32.multiply(background, color));
        if (!render(stack, font, x, y, graphics.pose().last().pose(), graphics.bufferSource(), time, selectedAt, FastColor.ARGB32.alpha(color) / 255.0F)) graphics.drawString(font, text, x, y, color, true);
        return true;
    }

    public static void close() {
        if (runeTarget != null) runeTarget.destroyBuffers();
        if (decodedTarget != null) decodedTarget.destroyBuffers();
        runeTarget = null;
        decodedTarget = null;
        targetWidth = 0;
        targetHeight = 0;
    }

    private static float elapsedSeconds(long since) {
        return Math.max(0L, Util.getMillis() - since) / 1000.0F;
    }

    private static boolean render(ItemStack stack, Font font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffers, float time, long seed, float alpha) {
        if (time >= DURATION_SECONDS) return false;
        ShaderInstance shader = SHADER.get();
        if (shader == null) return false;
        try {
            Component title = Component.translatable(stack.getDescriptionId());
            int width = Math.max(1, font.width(title));
            int scale = Math.max(1, Mth.ceil(Minecraft.getInstance().getWindow().getGuiScale()));
            if (shader != layerShader || seed != layerSeed || scale != layerScale || width != logicalWidth - PAD * 2 || !title.getString().equals(layerTitle)) prepareLayers(font, title, width, scale, seed, shader);
            buffers.endBatch();
            draw(shader, x, y, pose, time, seed, alpha);
            return true;
        } catch (RuntimeException exception) {
            SHADER.fail(exception);
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
            RenderSystem.enableDepthTest();
            return false;
        }
    }

    private static void draw(ShaderInstance shader, int x, int y, Matrix4f pose, float time, long seed, float alpha) {
        float glow = time < 0.25F ? 0.22F + time * 0.8F : time < 1.30F ? 1.0F : 1.0F - smoothstep(1.30F, 1.60F, time);
        shader.setSampler("RuneSampler", runeTarget.getColorTextureId());
        shader.setSampler("DecodedSampler", decodedTarget.getColorTextureId());
        shader.safeGetUniform("Time").set(time);
        shader.safeGetUniform("Progress").set(smoothstep(0.25F, 1.30F, time));
        shader.safeGetUniform("TexelSize").set(1.0F / targetWidth, 1.0F / targetHeight);
        shader.safeGetUniform("ShadowOffset").set(1.0F / logicalWidth, 1.0F / logicalHeight);
        shader.safeGetUniform("DistortionStrength").set(time < 1.30F ? 1.15F : 0.0F);
        shader.safeGetUniform("GlowIntensity").set(Math.max(0.0F, glow));
        shader.safeGetUniform("DissolveWidth").set(0.105F);
        shader.safeGetUniform("Seed").set((float) ((seed ^ (seed >>> 32)) & 0xffffL) / 65535.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.setShader(() -> shader);
        float left = x - PAD;
        float top = y - PAD;
        float right = left + logicalWidth;
        float bottom = top + logicalHeight;
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(pose, left, bottom, 0.0F).setUv(0.0F, 0.0F);
        quad.addVertex(pose, right, bottom, 0.0F).setUv(1.0F, 0.0F);
        quad.addVertex(pose, right, top, 0.0F).setUv(1.0F, 1.0F);
        quad.addVertex(pose, left, top, 0.0F).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void prepareLayers(Font font, Component title, int titleWidth, int scale, long seed, ShaderInstance shader) {
        logicalWidth = titleWidth + PAD * 2;
        logicalHeight = font.lineHeight + PAD * 2;
        int width = logicalWidth * scale;
        int height = logicalHeight * scale;
        ensureTargets(width, height);

        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        int[] scissorBox = new int[4];
        if (scissor) GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, scissorBox);
        RenderSystem.disableScissor();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.getModelViewStack().pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, width, height, 0.0F, -1000.0F, 1000.0F), VertexSorting.ORTHOGRAPHIC_Z);

        Component runes = runes(font, titleWidth, seed);
        float runeX = (titleWidth - font.width(runes)) * 0.5F + PAD;
        drawLayer(font, decodedTarget, title, PAD, 0.0F, scale);
        drawLayer(font, runeTarget, runes, runeX, 0.0F, scale);
        int shift = inkCenter(runeTarget, width, height) - inkCenter(decodedTarget, width, height);
        if (shift != 0) drawLayer(font, runeTarget, runes, runeX, shift / (float) scale, scale);

        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        RenderSystem.restoreProjectionMatrix();
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
        if (scissor) RenderSystem.enableScissor(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
        layerTitle = title.getString();
        layerSeed = seed;
        layerScale = scale;
        layerShader = shader;
    }

    private static void drawLayer(Font font, RenderTarget target, Component text, float x, float y, int scale) {
        target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        MultiBufferSource.BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
        font.drawInBatch(text, x, PAD + y, 0xffffffff, false, new Matrix4f().scale(scale), source, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        source.endBatch();
    }

    private static int inkCenter(RenderTarget target, int width, int height) {
        target.bindWrite(true);
        ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
        GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
        long sum = 0L;
        int count = 0;
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                if ((pixels.get((row * width + column) * 4 + 3) & 0xFF) <= INK_THRESHOLD) continue;
                sum += row;
                count++;
            }
        }
        return count == 0 ? 0 : (int) (sum / count);
    }

    private static Component runes(Font font, int availableWidth, long seed) {
        StringBuilder value = new StringBuilder();
        int width = 0;
        for (int index = 0; index < MAX_RUNES; index++) {
            String glyph = String.valueOf(CIPHER.charAt(Math.floorMod(mix(seed + index * 0x9E3779B97F4A7C15L), CIPHER.length())));
            int advance = font.width(Component.literal(glyph).withStyle(Style.EMPTY.withFont(RUNE_FONT)));
            if (width + advance > availableWidth) break;
            value.append(glyph);
            width += advance;
        }
        return Component.literal(value.toString()).withStyle(Style.EMPTY.withFont(RUNE_FONT));
    }

    private static void ensureTargets(int width, int height) {
        if (runeTarget != null && targetWidth == width && targetHeight == height) return;
        close();
        runeTarget = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        decodedTarget = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        runeTarget.setFilterMode(GL11.GL_LINEAR);
        decodedTarget.setFilterMode(GL11.GL_LINEAR);
        targetWidth = width;
        targetHeight = height;
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float x = Mth.clamp((value - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static int mix(long value) {
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        return (int) (value ^ (value >>> 31));
    }
}
