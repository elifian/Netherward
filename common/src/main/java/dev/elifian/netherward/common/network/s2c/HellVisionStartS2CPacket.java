package dev.elifian.netherward.common.network.s2c;

import dev.elifian.netherward.common.Netherward;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record HellVisionStartS2CPacket(int windUpTicks) implements CustomPacketPayload {
    public static final Type<HellVisionStartS2CPacket> TYPE = new Type<>(Netherward.id("hell_vision_start"));
    public static final StreamCodec<FriendlyByteBuf, HellVisionStartS2CPacket> STREAM_CODEC = CustomPacketPayload.codec(HellVisionStartS2CPacket::encode, HellVisionStartS2CPacket::decode);

    private static HellVisionStartS2CPacket decode(FriendlyByteBuf buffer) {
        return new HellVisionStartS2CPacket(buffer.readVarInt());
    }

    private void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.windUpTicks);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
