package dev.elifian.netherward.common.mixin.render.client;

import dev.elifian.netherward.common.client.compass.CompassTitleRenderer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "close", at = @At("HEAD"))
    private void netherward$releaseRenderResources(CallbackInfo callback) {
        CompassTitleRenderer.close();
    }
}
