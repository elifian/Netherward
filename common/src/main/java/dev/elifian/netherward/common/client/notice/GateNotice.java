package dev.elifian.netherward.common.client.notice;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.birthday.DeveloperBirthdays;
import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.damnation.Damnations;
import dev.elifian.netherward.common.gate.NetherGate;
import dev.elifian.netherward.common.init.NetherwardItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class GateNotice {
    private static final ResourceLocation FRAME = Netherward.id("textures/gui/notification/portal_sealed_frame.png");
    private static final ResourceLocation FILL = Netherward.id("textures/gui/notification/portal_sealed_fill.png");
    private static final int WIDTH = 224;
    private static final int HEIGHT = 52;
    private static final int INSET_LEFT = 8;
    private static final int INSET_TOP = 11;
    private static final int INSET_BOTTOM = 13;
    private static final int ICON_SIZE = 16;
    private static final int ICON_PADDING = 4;
    private static final int LINE_SPACING = 12;
    private static final double APPEAR_MILLIS = 180.0;
    private static final double FADE_MILLIS = 450.0;
    private static final double GRACE_MILLIS = 80.0;
    private static final double REPEAT_MILLIS = 1500.0;
    private static final float MIN_TEXT_ALPHA = 0.02F;

    private static long startedAtNanos = Long.MIN_VALUE;
    private static double holdMillis;
    private static Component title = Component.empty();
    private static Component detail = Component.empty();

    private GateNotice() {
    }

    public static boolean intercept(Component message) {
        if (!(message.getContents() instanceof TranslatableContents translated)) return false;
        switch (translated.getKey()) {
            case NetherGate.SEALED_MESSAGE -> show(Component.translatable("message.netherward.gate_sealed"), Component.translatable("message.netherward.compass_required_short"));
            case DeveloperBirthdays.MESSAGE -> show(Component.translatable("message.netherward.birthday_title"), message);
            default -> {
                if (!translated.getKey().startsWith(Damnations.NOTICE_PREFIX)) return false;
                show(Component.translatable(translated.getKey(), translated.getArgs()), Component.translatable(translated.getKey() + ".detail", translated.getArgs()));
            }
        }
        return true;
    }

    public static boolean render(GuiGraphics graphics) {
        double elapsed = elapsed();
        if (elapsed >= holdMillis + FADE_MILLIS + GRACE_MILLIS) return false;
        float opacity = opacity(elapsed);
        if (opacity <= MIN_TEXT_ALPHA) return true;
        Font font = Minecraft.getInstance().font;
        float appear = (float) Math.min(1.0, elapsed / APPEAR_MILLIS);
        int x = (graphics.guiWidth() - WIDTH) / 2;
        int y = graphics.guiHeight() - 95 - (int) ((1.0F - appear) * 7.0F);
        int innerHeight = HEIGHT - INSET_TOP - INSET_BOTTOM;
        int textTop = y + INSET_TOP + (innerHeight - LINE_SPACING - font.lineHeight + 1) / 2;
        int alpha = Mth.clamp((int) (255.0F * opacity), 6, 255);
        int centerX = x + WIDTH / 2;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacity);
        graphics.blit(FILL, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        graphics.blit(FRAME, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        graphics.renderItem(new ItemStack(NetherwardItems.INFERNAL_COMPASS.get()), x + INSET_LEFT + ICON_PADDING, y + INSET_TOP + (innerHeight - ICON_SIZE) / 2);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.drawString(font, title, centerX - font.width(title) / 2, textTop, alpha << 24 | 0xff6a24, false);
        graphics.drawString(font, detail, centerX - font.width(detail) / 2, textTop + LINE_SPACING, alpha << 24 | 0xd88b6c, false);
        RenderSystem.disableBlend();
        return true;
    }

    private static void show(Component newTitle, Component newDetail) {
        Minecraft client = Minecraft.getInstance();
        if (elapsed() < REPEAT_MILLIS || client.player == null || client.level == null) return;
        title = newTitle;
        detail = newDetail;
        startedAtNanos = System.nanoTime();
        holdMillis = Math.max(0.0, NetherwardServerConfig.sealNoticeSeconds() * 1000.0 - FADE_MILLIS);
    }

    private static double elapsed() {
        return startedAtNanos == Long.MIN_VALUE ? Double.MAX_VALUE : Math.max(0.0, (System.nanoTime() - startedAtNanos) / 1_000_000.0);
    }

    private static float opacity(double elapsed) {
        if (elapsed < APPEAR_MILLIS) return (float) (elapsed / APPEAR_MILLIS);
        if (elapsed < holdMillis) return 1.0F;
        return (float) Mth.clamp(1.0 - (elapsed - holdMillis) / FADE_MILLIS, 0.0, 1.0);
    }
}
