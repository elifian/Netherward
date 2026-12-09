package dev.elifian.netherward.common.client.transition;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.client.render.CoreShader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class HellVisionRenderer {
    private static final CoreShader SHADER = CoreShader.HELL_VISION;
    private static final Style RUNES = Style.EMPTY.withFont(Netherward.id("mystery"));
    private static final String CIPHER = "アイウエオカガキギクグケゲコゴサザセゼソゾタダツヅテデトドヌネハバパピフブプヘベペホボポムユヨリルロ";
    private static final float FLASH_SECONDS = 0.07F;
    private static final int SCATTERED_RUNES = 5;
    private static final int RUNE_COLOR = 0xff2a08;

    private HellVisionRenderer() {
    }

    public static void renderOverHud(GuiGraphics graphics) {
        if (!HellVision.visible()) return;
        graphics.flush();
        render(graphics, graphics.guiWidth(), graphics.guiHeight());
    }

    public static boolean renderOverScreen(GuiGraphics graphics, Screen screen) {
        if (!HellVision.coversScreen(screen) || HellVision.cover(partialTick()) <= 0.0F) return false;
        HellVision.holdCursor();
        graphics.fill(0, 0, screen.width, screen.height, 0xff000000);
        graphics.flush();
        render(graphics, screen.width, screen.height);
        return true;
    }

    private static void render(GuiGraphics graphics, int width, int height) {
        float partialTick = partialTick();
        float strength = HellVision.strength(partialTick);
        if (strength <= 0.0F) return;
        ShaderInstance shader = SHADER.get();
        if (shader == null) return;
        float seconds = HellVision.seconds();
        long flashSeed = mix(HellVision.seed() + (long) (seconds / FLASH_SECONDS) * 0x632BE59BD9B4E019L);
        boolean flash = unit(flashSeed) < HellVision.flashChance(partialTick);
        Sigil sigil = Sigil.of(flashSeed, width, height);
        try {
            shader.safeGetUniform("GuiSize").set((float) width, (float) height);
            shader.safeGetUniform("Time").set(seconds);
            shader.safeGetUniform("Strength").set(strength);
            shader.safeGetUniform("Cover").set(HellVision.cover(partialTick));
            shader.safeGetUniform("Flash").set(flash ? 1.0F : 0.0F);
            shader.safeGetUniform("Heartbeat").set(HellVision.heartbeat(partialTick));
            shader.safeGetUniform("Seed").set((float) (HellVision.seed() >>> 48) / 65535.0F);
            shader.safeGetUniform("Sigil").set(sigil.x(), sigil.y(), sigil.radius(), sigil.angle());
            drawPasses(shader, graphics.pose().last().pose(), width, height);
        } catch (RuntimeException exception) {
            SHADER.fail(exception);
            RenderSystem.defaultBlendFunc();
            return;
        }
        if (flash) drawRunes(graphics, Minecraft.getInstance().font, flashSeed, sigil, width, height);
    }

    private static void drawPasses(ShaderInstance shader, Matrix4f pose, int width, int height) {
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.setShader(() -> shader);
        shader.safeGetUniform("Pass").set(0.0F);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO);
        drawQuad(pose, width, height);
        shader.safeGetUniform("Pass").set(1.0F);
        RenderSystem.defaultBlendFunc();
        drawQuad(pose, width, height);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    private static void drawQuad(Matrix4f pose, int width, int height) {
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(pose, 0.0F, height, 0.0F).setUv(0.0F, 1.0F);
        quad.addVertex(pose, width, height, 0.0F).setUv(1.0F, 1.0F);
        quad.addVertex(pose, width, 0.0F, 0.0F).setUv(1.0F, 0.0F);
        quad.addVertex(pose, 0.0F, 0.0F, 0.0F).setUv(0.0F, 0.0F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }

    private static void drawRunes(GuiGraphics graphics, Font font, long flashSeed, Sigil sigil, int width, int height) {
        float ringRadius = sigil.radius() * 1.12F;
        int runeScale = Math.max(1, Math.round(sigil.radius() * 0.16F / font.lineHeight));
        int count = Mth.clamp((int) (Mth.TWO_PI * ringRadius / (font.lineHeight * runeScale * 1.4F)), 6, 32);
        for (int i = 0; i < count; i++) {
            float angle = sigil.angle() + Mth.TWO_PI * i / count;
            drawRune(graphics, font, flashSeed + i, Math.round(sigil.x() + Mth.cos(angle) * ringRadius), Math.round(sigil.y() + Mth.sin(angle) * ringRadius), runeScale, 0xd0);
        }
        for (int i = 0; i < SCATTERED_RUNES; i++) {
            long runeSeed = mix(flashSeed + 0x51L * (i + 1));
            int scale = 3 + (int) (unit(runeSeed >>> 8) * 4.0F);
            drawRune(graphics, font, runeSeed, Math.round(unit(runeSeed) * width), Math.round(unit(runeSeed >>> 16) * height), scale, 0x60 + (int) (unit(runeSeed >>> 32) * 0x70));
        }
        graphics.flush();
    }

    private static void drawRune(GuiGraphics graphics, Font font, long runeSeed, int x, int y, int scale, int alpha) {
        Component rune = Component.literal(String.valueOf(CIPHER.charAt(Math.floorMod(mix(runeSeed), CIPHER.length())))).withStyle(RUNES);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(scale, scale, 1.0F);
        graphics.drawString(font, rune, -font.width(rune) / 2, -font.lineHeight / 2, alpha << 24 | RUNE_COLOR, false);
        pose.popPose();
    }

    private static float partialTick() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
    }

    private static float unit(long value) {
        return (value & 0xffffffL) / (float) 0x1000000;
    }

    private static long mix(long value) {
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private record Sigil(float x, float y, float radius, float angle) {
        static Sigil of(long flashSeed, int width, int height) {
            long sigilSeed = mix(flashSeed ^ 0x2545F4914F6CDD1DL);
            float radius = height * (0.20F + unit(sigilSeed) * 0.16F);
            float x = width * (0.25F + unit(sigilSeed >>> 20) * 0.5F);
            float y = height * (0.30F + unit(sigilSeed >>> 40) * 0.4F);
            return new Sigil(x, y, radius, unit(sigilSeed >>> 12) * Mth.TWO_PI);
        }
    }
}
