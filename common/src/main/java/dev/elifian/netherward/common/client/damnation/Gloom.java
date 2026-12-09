package dev.elifian.netherward.common.client.damnation;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A beating vignette over a soul just dragged into the Nether, lighter than vanilla darkness, that fades out. */
public final class Gloom {
    private static final ResourceLocation VIGNETTE = ResourceLocation.withDefaultNamespace("textures/misc/vignette.png");
    private static final int RISE_TICKS = 10;
    private static final int HOLD_TICKS = 60;
    private static final int TICKS = 160;
    private static final float BEAT_TICKS = 36.0F;
    private static final float STRENGTH = 0.9F;

    private static int age = -1;

    private Gloom() {
    }

    public static void begin() {
        age = 0;
    }

    public static void tick() {
        if (age < 0 || Minecraft.getInstance().isPaused()) return;
        if (++age > TICKS) age = -1;
    }

    public static void forget() {
        age = -1;
    }

    public static void render(GuiGraphics graphics, float partialTick) {
        if (age < 0) return;
        float time = age + partialTick;
        float fade = 1.0F - Mth.clamp((time - HOLD_TICKS) / (TICKS - HOLD_TICKS), 0.0F, 1.0F);
        float envelope = Math.min(time / RISE_TICKS, 1.0F) * fade * fade;
        float beat = 0.7F + 0.3F * Mth.cos(time * Mth.TWO_PI / BEAT_TICKS);
        float strength = STRENGTH * envelope * beat;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
        graphics.setColor(strength * 0.7F, strength, strength, 1.0F);
        graphics.blit(VIGNETTE, 0, 0, -90, 0.0F, 0.0F, width, height, width, height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
