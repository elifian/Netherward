package dev.elifian.netherward.common.mixin.tooltip.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.client.tooltip.TooltipFrames;
import dev.elifian.netherward.common.client.tooltip.TooltipTarget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TooltipRenderUtil.class)
abstract class TooltipRenderUtilMixin {
    @WrapMethod(method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIII)V")
    private static void netherward$renderFrame(GuiGraphics graphics, int x, int y, int width, int height, int z, Operation<Void> original) {
        if (!TooltipFrames.render(graphics, TooltipTarget.get(), x, y, width, height, z)) original.call(graphics, x, y, width, height, z);
    }
}
