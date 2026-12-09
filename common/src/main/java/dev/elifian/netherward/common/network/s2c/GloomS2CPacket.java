package dev.elifian.netherward.common.network.s2c;

import dev.elifian.netherward.common.Netherward;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record GloomS2CPacket() implements CustomPacketPayload {
    public static final Type<GloomS2CPacket> TYPE = new Type<>(Netherward.id("gloom"));
    public static final StreamCodec<FriendlyByteBuf, GloomS2CPacket> STREAM_CODEC = StreamCodec.unit(new GloomS2CPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
