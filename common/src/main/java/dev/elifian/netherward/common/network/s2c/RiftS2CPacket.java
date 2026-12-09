package dev.elifian.netherward.common.network.s2c;

import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.damnation.RiftGlimpse;
import dev.elifian.netherward.common.damnation.RiftPhase;
import dev.elifian.netherward.common.damnation.RiftSurface;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** {@code elapsed} is how far along the rift already is for a player who starts seeing it late; {@code spreadFrom} is the tick the glimpse arrived at; {@code glimpse} is sent only while the body sinks. */
public record RiftS2CPacket(int entity, RiftPhase phase, RiftSurface surface, int blockState, Vec3 root, int ticks, int elapsed, int spreadFrom, Optional<RiftGlimpse> glimpse) implements CustomPacketPayload {
    public static final Type<RiftS2CPacket> TYPE = new Type<>(Netherward.id("rift"));
    public static final StreamCodec<FriendlyByteBuf, RiftS2CPacket> STREAM_CODEC = CustomPacketPayload.codec(RiftS2CPacket::encode, RiftS2CPacket::decode);

    public RiftS2CPacket at(int elapsed) {
        return new RiftS2CPacket(this.entity, this.phase, this.surface, this.blockState, this.root, this.ticks, elapsed, this.spreadFrom, this.glimpse);
    }

    public RiftS2CPacket glimpsed(RiftGlimpse glimpse, int spreadFrom) {
        return new RiftS2CPacket(this.entity, this.phase, this.surface, this.blockState, this.root, this.ticks, this.elapsed, spreadFrom, Optional.of(glimpse));
    }

    private static RiftS2CPacket decode(FriendlyByteBuf buffer) {
        return new RiftS2CPacket(buffer.readVarInt(), buffer.readEnum(RiftPhase.class), buffer.readEnum(RiftSurface.class), buffer.readVarInt(), buffer.readVec3(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readOptional(RiftGlimpse::read));
    }

    private void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entity);
        buffer.writeEnum(this.phase);
        buffer.writeEnum(this.surface);
        buffer.writeVarInt(this.blockState);
        buffer.writeVec3(this.root);
        buffer.writeVarInt(this.ticks);
        buffer.writeVarInt(this.elapsed);
        buffer.writeVarInt(this.spreadFrom);
        buffer.writeOptional(this.glimpse, (target, glimpse) -> glimpse.write(target));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
