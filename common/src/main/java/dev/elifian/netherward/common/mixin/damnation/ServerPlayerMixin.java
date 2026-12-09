package dev.elifian.netherward.common.mixin.damnation;

import dev.elifian.netherward.common.damnation.Damnations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At("TAIL"))
    private void netherward$freeSoul(DamageSource source, CallbackInfo callback) {
        Damnations.release((ServerPlayer) (Object) this);
    }
}
