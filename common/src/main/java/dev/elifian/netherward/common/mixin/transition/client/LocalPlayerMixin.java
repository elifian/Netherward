package dev.elifian.netherward.common.mixin.transition.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.elifian.netherward.common.client.transition.HellTravelSound;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
    @WrapWithCondition(method = "handleConfusionTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundManager;play(Lnet/minecraft/client/resources/sounds/SoundInstance;)V"), require = 0)
    private boolean netherward$replacePortalTrigger(SoundManager soundManager, SoundInstance sound) {
        return !HellTravelSound.replacePortalTrigger();
    }
}
