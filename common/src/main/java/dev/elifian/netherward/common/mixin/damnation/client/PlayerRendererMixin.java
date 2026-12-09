package dev.elifian.netherward.common.mixin.damnation.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.elifian.netherward.common.client.damnation.Rifts;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin {
    @WrapMethod(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void netherward$sinkIntoRift(AbstractClientPlayer player, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, Operation<Void> original) {
        float depth = Rifts.depth(player, partialTick);
        if (depth <= 0.0F) {
            original.call(player, yaw, partialTick, pose, buffers, light);
            return;
        }
        pose.pushPose();
        pose.translate(0.0F, -depth, 0.0F);
        original.call(player, yaw, partialTick, pose, buffers, light);
        pose.popPose();
    }
}
