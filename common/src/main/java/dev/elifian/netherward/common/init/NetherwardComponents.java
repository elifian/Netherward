package dev.elifian.netherward.common.init;

import com.mojang.serialization.Codec;
import dev.elifian.netherward.common.component.BoundSoul;
import dev.elifian.netherward.common.component.PortalTarget;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.function.Supplier;

public final class NetherwardComponents {
    public static final Supplier<DataComponentType<PortalTarget>> PORTAL_TARGET = Services.REGISTRATION.registerDataComponent("portal_target",
            builder -> builder.persistent(PortalTarget.CODEC).networkSynchronized(PortalTarget.STREAM_CODEC));
    public static final Supplier<DataComponentType<BoundSoul>> BOUND_SOUL = Services.REGISTRATION.registerDataComponent("bound_soul",
            builder -> builder.persistent(BoundSoul.CODEC).networkSynchronized(BoundSoul.STREAM_CODEC));
    /** Game time at which the compass may take or release a soul again. */
    public static final Supplier<DataComponentType<Long>> RECOVERS_AT = Services.REGISTRATION.registerDataComponent("recovers_at",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    private NetherwardComponents() {
    }

    public static void init() {
    }
}