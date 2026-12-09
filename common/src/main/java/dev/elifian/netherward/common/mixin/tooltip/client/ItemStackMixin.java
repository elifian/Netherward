package dev.elifian.netherward.common.mixin.tooltip.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.elifian.netherward.common.client.tooltip.TooltipFrames;
import dev.elifian.netherward.common.client.tooltip.TooltipTarget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    /** EMI and other overlays build an item tooltip from its lines and draw it without naming the stack; search indexing builds them off the render thread. */
    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void netherward$offerFramedTooltip(Item.TooltipContext context, Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> callback) {
        ItemStack self = (ItemStack) (Object) this;
        List<Component> lines = callback.getReturnValue();
        if (RenderSystem.isOnRenderThread() && !lines.isEmpty() && TooltipFrames.styles(self)) TooltipTarget.offerCandidate(self, lines.getFirst().getString());
    }
}
