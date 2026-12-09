package dev.elifian.netherward.common.mixin.tooltip.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.client.tooltip.TooltipLines;
import dev.elifian.netherward.common.client.tooltip.TooltipTarget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(GuiGraphics.class)
abstract class GuiGraphicsMixin {
    /** Released in finally: a RETURN injector was skipped after an EMI recipe output tooltip and left that stack framing every later tooltip. */
    @WrapMethod(method = "renderTooltipInternal")
    private void netherward$frameClaimedTooltip(Font font, List<ClientTooltipComponent> components, int mouseX, int mouseY, ClientTooltipPositioner positioner, Operation<Void> original) {
        String title = !components.isEmpty() && components.getFirst() instanceof ClientTextTooltipAccessor text ? netherward$plain(text.netherward$text()) : "";
        boolean claimed = TooltipTarget.claimCandidate(title);
        try {
            original.call(font, components, mouseX, mouseY, positioner);
        } finally {
            if (claimed) TooltipTarget.clear();
        }
    }

    @ModifyVariable(method = "renderTooltipInternal", at = @At("HEAD"), argsOnly = true)
    private List<ClientTooltipComponent> netherward$decorateTooltipLines(List<ClientTooltipComponent> components) {
        return TooltipLines.decorate(components, TooltipTarget.get());
    }

    @Unique
    private static String netherward$plain(FormattedCharSequence text) {
        StringBuilder plain = new StringBuilder();
        text.accept((index, style, codePoint) -> {
            plain.appendCodePoint(codePoint);
            return true;
        });
        return plain.toString();
    }

    @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V")
    private void netherward$targetItemTooltip(Font font, ItemStack stack, int mouseX, int mouseY, Operation<Void> original) {
        TooltipTarget.set(stack);
        try {
            original.call(font, stack, mouseX, mouseY);
        } finally {
            TooltipTarget.clear();
        }
    }
}
