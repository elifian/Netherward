package dev.elifian.netherward.common.client.tooltip;

import dev.elifian.netherward.common.client.compass.CompassTitleRenderer;
import dev.elifian.netherward.common.compat.tooltipoverhaul.TooltipOverhaulCompat;
import dev.elifian.netherward.common.compat.tooltipoverhaul.TooltipOverhaulHeader;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public final class TooltipLines {
    private TooltipLines() {
    }

    public static List<ClientTooltipComponent> decorate(List<ClientTooltipComponent> lines, ItemStack stack) {
        if (lines.isEmpty() || !TooltipFrames.styles(stack)) return lines;
        List<ClientTooltipComponent> decorated = new ArrayList<>(lines);
        ClientTooltipComponent title = new TitleLine(lines.get(0));
        decorated.set(0, TooltipOverhaulCompat.isLoaded() ? new TooltipOverhaulHeader(stack, title, lines) : title);
        return decorated;
    }

    private record TitleLine(ClientTooltipComponent line) implements ClientTooltipComponent {
        @Override
        public int getHeight() {
            return this.line.getHeight();
        }

        @Override
        public int getWidth(Font font) {
            return this.line.getWidth(font);
        }

        @Override
        public void renderText(Font font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffers) {
            if (!CompassTitleRenderer.renderTooltipTitle(font, x, y, pose, buffers)) this.line.renderText(font, x, y, pose, buffers);
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            this.line.renderImage(font, x, y, graphics);
        }
    }
}
