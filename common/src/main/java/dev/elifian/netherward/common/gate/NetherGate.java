package dev.elifian.netherward.common.gate;

import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.damnation.Damnations;
import dev.elifian.netherward.common.init.NetherwardSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;

public final class NetherGate {
    public static final String SEALED_MESSAGE = "message.netherward.compass_required";

    private NetherGate() {
    }

    public static boolean allowTravel(ServerPlayer player, DimensionTransition transition) {
        if (Damnations.isDelivering(player)) return true;
        ResourceKey<Level> origin = player.level().dimension();
        ResourceKey<Level> destination = transition.newLevel().dimension();
        if (origin.equals(destination) || !origin.equals(Level.NETHER) && !destination.equals(Level.NETHER)) return true;
        BlockPos portal = player.portalProcess != null ? player.portalProcess.getEntryPosition() : null;
        if (origin.equals(Level.NETHER) && portal != null && Damnations.isHeld(player)) {
            refuse(player, Damnations.HELD_MESSAGE);
            return false;
        }
        if (destination.equals(Level.NETHER) && NetherwardServerConfig.blockNether() && !CompassTargets.carriesCompass(player)) {
            refuse(player, SEALED_MESSAGE);
            return false;
        }
        if (HellCrossings.isCrossing(player)) return true;
        if (portal == null || !NetherwardServerConfig.hellVision()) {
            CompassTargets.depart(player, origin, portal);
            return true;
        }
        HellCrossings.begin(player, () -> {
            CompassTargets.depart(player, origin, portal);
            player.changeDimension(transition);
        });
        return false;
    }

    private static void refuse(ServerPlayer player, String message) {
        if (NetherwardServerConfig.sealNotice()) player.displayClientMessage(Component.translatable(message).withStyle(ChatFormatting.RED), true);
        if (NetherwardServerConfig.sealSound()) player.playNotifySound(NetherwardSounds.GATE_SEALED, SoundSource.MASTER, 1.0F, 1.0F);
    }
}
