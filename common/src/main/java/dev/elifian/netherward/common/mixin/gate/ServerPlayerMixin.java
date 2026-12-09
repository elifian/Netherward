package dev.elifian.netherward.common.mixin.gate;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.damnation.Damnations;
import dev.elifian.netherward.common.gate.CompassTargets;
import dev.elifian.netherward.common.gate.NetherGate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @WrapMethod(method = "changeDimension")
    private Entity netherward$guardNetherTravel(DimensionTransition transition, Operation<Entity> original) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!NetherGate.allowTravel(player, transition)) return null;
        Entity arrived = original.call(transition);
        if (arrived != null) {
            CompassTargets.arrive(player);
            Damnations.arrived(player);
        }
        return arrived;
    }
}
