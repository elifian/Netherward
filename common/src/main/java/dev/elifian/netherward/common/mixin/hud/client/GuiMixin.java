package dev.elifian.netherward.common.mixin.hud.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.elifian.netherward.common.client.compass.CompassTitleRenderer;
import dev.elifian.netherward.common.client.damnation.Gloom;
import dev.elifian.netherward.common.client.notice.GateNotice;
import dev.elifian.netherward.common.client.transition.HellVisionRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
    @Shadow
    private ItemStack lastToolHighlight;

    @WrapMethod(method = "setOverlayMessage")
    private void netherward$interceptNotice(Component message, boolean animateColor, Operation<Void> original) {
        if (!GateNotice.intercept(message)) original.call(message, animateColor);
    }

    @WrapMethod(method = "renderOverlayMessage")
    private void netherward$renderNotice(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
        if (!GateNotice.render(graphics)) original.call(graphics, delta);
    }

    @WrapOperation(method = {"renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;)V", "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)I"), require = 0)
    private int netherward$renderSelectedName(GuiGraphics graphics, Font font, Component text, int x, int y, int width, int color, Operation<Integer> original) {
        if (CompassTitleRenderer.renderSelectedName(graphics, font, this.lastToolHighlight, text, x, y, width, color)) return x + width;
        return original.call(graphics, font, text, x, y, width, color);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void netherward$renderGloom(GuiGraphics graphics, DeltaTracker delta, CallbackInfo callback) {
        Gloom.render(graphics, delta.getGameTimeDeltaPartialTick(false));
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void netherward$renderHellVision(GuiGraphics graphics, DeltaTracker delta, CallbackInfo callback) {
        HellVisionRenderer.renderOverHud(graphics);
    }
}
