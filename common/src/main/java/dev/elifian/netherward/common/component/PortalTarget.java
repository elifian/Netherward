package dev.elifian.netherward.common.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record PortalTarget(ResourceKey<Level> dimension, BlockPos pos) {
    public static final Codec<PortalTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(PortalTarget::dimension),
            BlockPos.CODEC.fieldOf("pos").forGetter(PortalTarget::pos)
    ).apply(instance, PortalTarget::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortalTarget> STREAM_CODEC = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.DIMENSION), PortalTarget::dimension,
            BlockPos.STREAM_CODEC, PortalTarget::pos,
            PortalTarget::new
    );
}