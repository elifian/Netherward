package dev.elifian.netherward.common.mixin.transition.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.client.transition.HellTravelSound;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @WrapMethod(method = "levelEvent")
    private void netherward$replacePortalTravel(int type, BlockPos pos, int data, Operation<Void> original) {
        if (type != LevelEvent.SOUND_PORTAL_TRAVEL || !HellTravelSound.replacePortalTravel()) original.call(type, pos, data);
    }
}
