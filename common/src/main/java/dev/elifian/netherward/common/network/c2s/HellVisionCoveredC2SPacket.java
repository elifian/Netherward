package dev.elifian.netherward.common.network.c2s;

import dev.elifian.netherward.common.Netherward;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record HellVisionCoveredC2SPacket() implements CustomPacketPayload {
    public static final Type<HellVisionCoveredC2SPacket> TYPE = new Type<>(Netherward.id("hell_vision_covered"));
    public static final StreamCodec<FriendlyByteBuf, HellVisionCoveredC2SPacket> STREAM_CODEC = StreamCodec.unit(new HellVisionCoveredC2SPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
