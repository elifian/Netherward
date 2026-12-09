package dev.elifian.netherward.common.client.tooltip;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.config.NetherwardClientConfig;
import dev.elifian.netherward.common.init.NetherwardItems;
import dev.elifian.netherward.common.item.InfernalCompassItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public final class TooltipFrames {
    private static final Frame COMPASS_FRAME = new Frame(Netherward.id("textures/gui/tooltip/compass_frame_fill.png"), Netherward.id("textures/gui/tooltip/compass_frame.png"), 100, 108, 8, 14, 8, 14, 16, 86, 7, 92, new Band(25, 28, 71, 74, 25), new Band(18, 42, 58, 82, 18));
    private static final Frame PARTS_FRAME = new Frame(Netherward.id("textures/gui/tooltip/parts_frame_fill.png"), Netherward.id("textures/gui/tooltip/parts_frame.png"), 92, 100, 4, 6, 4, 10, 11, 88, 3, 88, new Band(12, 46, 46, 80, 12), new Band(4, 36, 56, 88, 4));

    private TooltipFrames() {
    }

    public static boolean render(GuiGraphics graphics, ItemStack stack, int x, int y, int width, int height, int z) {
        Frame frame = frameFor(stack);
        if (frame == null || !NetherwardClientConfig.tooltipFrame()) return false;
        int outerX = x - TooltipRenderUtil.PADDING_LEFT - frame.left();
        int outerY = y - TooltipRenderUtil.PADDING_TOP - frame.top();
        int outerWidth = width + TooltipRenderUtil.PADDING_LEFT + TooltipRenderUtil.PADDING_RIGHT + frame.left() + frame.right();
        int outerHeight = height + TooltipRenderUtil.PADDING_TOP + TooltipRenderUtil.PADDING_BOTTOM + frame.top() + frame.bottom();
        if (outerWidth <= 0 || outerHeight <= 0) return false;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, z);
        draw(graphics, frame.fill(), frame, outerX, outerY, outerWidth, outerHeight);
        draw(graphics, frame.texture(), frame, outerX, outerY, outerWidth, outerHeight);
        pose.popPose();
        return true;
    }

    private static void draw(GuiGraphics graphics, ResourceLocation texture, Frame frame, int outerX, int outerY, int outerWidth, int outerHeight) {
        int bottomHeight = frame.height() - frame.sideBottom() - 1;
        Band side = new Band(frame.lineLeft() + 1, 0, 0, frame.lineRight(), frame.lineLeft() + 1);
        drawBand(graphics, texture, frame, frame.topBand(), outerX, outerY, outerWidth, frame.sideTop(), 0, frame.sideTop());
        drawBand(graphics, texture, frame, side, outerX, outerY + frame.sideTop(), outerWidth, outerHeight - frame.sideTop() - bottomHeight, frame.sideTop(), 1);
        drawBand(graphics, texture, frame, frame.bottomBand(), outerX, outerY + outerHeight - bottomHeight, outerWidth, bottomHeight, frame.sideBottom() + 1, bottomHeight);
    }

    private static void drawBand(GuiGraphics graphics, ResourceLocation texture, Frame frame, Band band, int x, int y, int outerWidth, int bandHeight, int v, int sourceHeight) {
        int rightWidth = frame.width() - band.right();
        int centerWidth = band.centerEnd() - band.centerStart();
        blit(graphics, texture, frame, x + band.left(), y, outerWidth - band.left() - rightWidth, bandHeight, band.line(), v, 1, sourceHeight);
        blit(graphics, texture, frame, x, y, band.left(), bandHeight, 0, v, band.left(), sourceHeight);
        blit(graphics, texture, frame, x + outerWidth - rightWidth, y, rightWidth, bandHeight, band.right(), v, rightWidth, sourceHeight);
        blit(graphics, texture, frame, x + (outerWidth - centerWidth) / 2, y, centerWidth, bandHeight, band.centerStart(), v, centerWidth, sourceHeight);
    }

    private static void blit(GuiGraphics graphics, ResourceLocation texture, Frame frame, int x, int y, int width, int height, int u, int v, int sourceWidth, int sourceHeight) {
        if (width > 0 && height > 0) graphics.blit(texture, x, y, width, height, u, v, sourceWidth, sourceHeight, frame.width(), frame.height());
    }

    public static boolean styles(ItemStack stack) {
        return frameFor(stack) != null;
    }

    private static Frame frameFor(ItemStack stack) {
        if (stack.getItem() instanceof InfernalCompassItem) return COMPASS_FRAME;
        for (Supplier<Item> part : NetherwardItems.PARTS) if (stack.is(part.get())) return PARTS_FRAME;
        return null;
    }

    /**
     * Columns of the top or bottom band: {@code 0..left} and {@code right..width} stay at the corners, {@code centerStart..centerEnd} stays centered,
     * and column {@code line} stretches over the rest, so ornaments keep their size on tooltips of any width.
     */
    private record Band(int left, int centerStart, int centerEnd, int right, int line) {
    }

    /**
     * {@code left..bottom} put the frame around the padded tooltip; texture rows {@code sideTop..sideBottom} repeat along the sides,
     * whose lines end at columns {@code lineLeft} and {@code lineRight}.
     */
    private record Frame(ResourceLocation fill, ResourceLocation texture, int width, int height, int left, int top, int right, int bottom, int sideTop, int sideBottom, int lineLeft, int lineRight, Band topBand, Band bottomBand) {
    }
}
