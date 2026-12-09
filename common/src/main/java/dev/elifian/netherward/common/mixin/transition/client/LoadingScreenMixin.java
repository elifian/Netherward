package dev.elifian.netherward.common.mixin.transition.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.client.transition.HellVisionRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ReceivingLevelScreen.class, ProgressScreen.class, LevelLoadingScreen.class})
abstract class LoadingScreenMixin {
    @WrapMethod(method = "render")
    private void netherward$renderHellVision(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
        if (!HellVisionRenderer.renderOverScreen(graphics, (Screen) (Object) this)) original.call(graphics, mouseX, mouseY, partialTick);
    }
}
