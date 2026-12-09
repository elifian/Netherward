package dev.elifian.netherward.common.mixin.tooltip.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.client.tooltip.TooltipTarget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V")
    private void netherward$targetContainerTooltip(GuiGraphics graphics, int mouseX, int mouseY, Operation<Void> original) {
        TooltipTarget.set(this.hoveredSlot != null ? this.hoveredSlot.getItem() : ItemStack.EMPTY);
        try {
            original.call(graphics, mouseX, mouseY);
        } finally {
            TooltipTarget.clear();
        }
    }
}
