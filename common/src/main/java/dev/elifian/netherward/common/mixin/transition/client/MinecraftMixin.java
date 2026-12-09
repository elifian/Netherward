package dev.elifian.netherward.common.mixin.transition.client;

import dev.elifian.netherward.common.client.transition.HellTravelSound;
import dev.elifian.netherward.common.client.transition.HellVision;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "setLevel", at = @At("HEAD"))
    private void netherward$leaveLevel(ClientLevel level, ReceivingLevelScreen.Reason reason, CallbackInfo callback) {
        HellTravelSound.leave(reason);
    }

    @Inject(method = "setLevel", at = @At("TAIL"))
    private void netherward$arriveInLevel(ClientLevel level, ReceivingLevelScreen.Reason reason, CallbackInfo callback) {
        HellVision.arrive();
        HellTravelSound.arrive();
    }
}
