package dev.elifian.netherward.common.init;

import dev.elifian.netherward.common.client.damnation.Gloom;
import dev.elifian.netherward.common.client.damnation.Rifts;
import dev.elifian.netherward.common.client.transition.HellVision;
import dev.elifian.netherward.common.gate.HellCrossings;
import dev.elifian.netherward.common.network.c2s.HellVisionCoveredC2SPacket;
import dev.elifian.netherward.common.network.s2c.GloomS2CPacket;
import dev.elifian.netherward.common.network.s2c.HellVisionStartS2CPacket;
import dev.elifian.netherward.common.network.s2c.RiftS2CPacket;
import dev.elifian.netherward.common.platform.Services;

public final class NetherwardNetwork {
    private NetherwardNetwork() {
    }

    public static void init() {
        Services.NETWORK.registerServerbound(HellVisionCoveredC2SPacket.TYPE, HellVisionCoveredC2SPacket.STREAM_CODEC, (packet, sender) -> HellCrossings.complete(sender));
        Services.NETWORK.registerClientbound(HellVisionStartS2CPacket.TYPE, HellVisionStartS2CPacket.STREAM_CODEC, packet -> HellVision.begin(packet.windUpTicks()));
        Services.NETWORK.registerClientbound(GloomS2CPacket.TYPE, GloomS2CPacket.STREAM_CODEC, packet -> Gloom.begin());
        Services.NETWORK.registerClientbound(RiftS2CPacket.TYPE, RiftS2CPacket.STREAM_CODEC, Rifts::open);
    }
}
