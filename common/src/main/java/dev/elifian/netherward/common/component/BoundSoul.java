package dev.elifian.netherward.common.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/** Player held by a compass; {@code token} tells this binding apart from earlier ones of the same player. */
public record BoundSoul(UUID player, String name, UUID token) {
    public static final Codec<BoundSoul> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("player").forGetter(BoundSoul::player),
            Codec.STRING.fieldOf("name").forGetter(BoundSoul::name),
            UUIDUtil.CODEC.fieldOf("token").forGetter(BoundSoul::token)
    ).apply(instance, BoundSoul::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BoundSoul> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, BoundSoul::player,
            ByteBufCodecs.STRING_UTF8, BoundSoul::name,
            UUIDUtil.STREAM_CODEC, BoundSoul::token,
            BoundSoul::new
    );
}
