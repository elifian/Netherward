package dev.elifian.netherward.common.compat.tooltipoverhaul;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.elifian.netherward.common.client.tooltip.TooltipTarget;
import dev.elifian.netherward.common.item.InfernalCompassItem;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.List;

public final class TooltipOverhaulHeader implements ClientTooltipComponent {
    private static final int ICON_SIZE = 22;
    private static final float ICON_SCALE = 1.35F;
    private static final float ICON_ANIMATION_MILLIS = 600.0F;
    private static final float ICON_TILT_DEGREES = 18.0F;
    private static final float ITEM_DEPTH = 150.0F;
    private static final int TITLE_GAP = 6;
    private static final int DIVIDER_GAP = 3;
    private static final float DIVIDER_INSET = 0.1F;
    private static final int DIVIDER_COLOR = 0xC23A22;

    private final ItemStack stack;
    private final ClientTooltipComponent title;
    private final List<ClientTooltipComponent> lines;
    private final IconSlot slot;

    public TooltipOverhaulHeader(ItemStack stack, ClientTooltipComponent title, List<ClientTooltipComponent> lines) {
        this.stack = stack;
        this.title = title;
        this.lines = lines;
        this.slot = stack.getItem() instanceof InfernalCompassItem ? IconSlot.INFERNAL : IconSlot.PLAIN;
    }

    @Override
    public int getHeight() {
        return ICON_SIZE + DIVIDER_GAP + 1;
    }

    @Override
    public int getWidth(Font font) {
        return ICON_SIZE + TITLE_GAP + this.title.getWidth(font);
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffers) {
        this.title.renderText(font, this.titleX(x), this.titleY(font, y), pose, buffers);
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        this.renderIconSlot(graphics, x, y);
        float progress = Mth.clamp((Util.getMillis() - TooltipTarget.shownAt()) / ICON_ANIMATION_MILLIS, 0.0F, 1.0F);
        float tilt = ICON_TILT_DEGREES * (1.0F - progress);
        float scale = ICON_SCALE * (1.0F - 0.12F * (1.0F - progress) + 0.2F * Mth.sin(Mth.PI * progress));
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + ICON_SIZE / 2.0F, y + ICON_SIZE / 2.0F, ITEM_DEPTH);
        pose.mulPose(Axis.XP.rotationDegrees(tilt));
        pose.mulPose(Axis.YP.rotationDegrees(-tilt * 0.6F));
        pose.scale(scale, scale, scale);
        pose.translate(0.0F, 0.0F, -ITEM_DEPTH);
        graphics.renderItem(this.stack, -8, -8);
        pose.popPose();
        this.title.renderImage(font, this.titleX(x), this.titleY(font, y), graphics);
        this.renderDivider(font, x, y + ICON_SIZE + DIVIDER_GAP, graphics);
    }

    private int titleX(int x) {
        return x + ICON_SIZE + TITLE_GAP;
    }

    private int titleY(Font font, int y) {
        return y + (ICON_SIZE - font.lineHeight + 1) / 2;
    }

    private void renderIconSlot(GuiGraphics graphics, int x, int y) {
        int right = x + ICON_SIZE;
        int bottom = y + ICON_SIZE;
        graphics.fill(x, y, right, bottom, this.slot.fill);
        graphics.fill(x, y - 1, right, y, this.slot.border);
        graphics.fill(x, bottom, right, bottom + 1, this.slot.border);
        graphics.fill(x - 1, y, x, bottom, this.slot.border);
        graphics.fill(right, y, right + 1, bottom, this.slot.border);
    }

    private void renderDivider(Font font, int x, int y, GuiGraphics graphics) {
        int width = this.getWidth(font);
        for (ClientTooltipComponent line : this.lines) width = Math.max(width, line.getWidth(font));
        float left = x + width * DIVIDER_INSET;
        float right = x + width * (1.0F - DIVIDER_INSET);
        float center = (left + right) / 2.0F;
        int solid = 0xFF000000 | DIVIDER_COLOR;
        Matrix4f pose = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        buffer.addVertex(pose, left, y, 0.0F).setColor(DIVIDER_COLOR);
        buffer.addVertex(pose, left, y + 1, 0.0F).setColor(DIVIDER_COLOR);
        buffer.addVertex(pose, center, y + 1, 0.0F).setColor(solid);
        buffer.addVertex(pose, center, y, 0.0F).setColor(solid);
        buffer.addVertex(pose, center, y, 0.0F).setColor(solid);
        buffer.addVertex(pose, center, y + 1, 0.0F).setColor(solid);
        buffer.addVertex(pose, right, y + 1, 0.0F).setColor(DIVIDER_COLOR);
        buffer.addVertex(pose, right, y, 0.0F).setColor(DIVIDER_COLOR);
    }

    private enum IconSlot {
        PLAIN(0x903E3E3E, 0x905E5E5E),
        INFERNAL(0x90541612, 0x90A0302A);

        private final int fill;
        private final int border;

        IconSlot(int fill, int border) {
            this.fill = fill;
            this.border = border;
        }
    }
}
