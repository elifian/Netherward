package dev.elifian.netherward.common.init;

import dev.elifian.netherward.common.Netherward;
import net.minecraft.sounds.SoundEvent;

public final class NetherwardSounds {
    public static final SoundEvent GATE_SEALED = SoundEvent.createVariableRangeEvent(Netherward.id("gate_sealed"));
    public static final SoundEvent HELL_PORTAL = SoundEvent.createVariableRangeEvent(Netherward.id("hell_portal"));
    public static final SoundEvent HELL_TRAVEL = SoundEvent.createVariableRangeEvent(Netherward.id("hell_travel"));

    private NetherwardSounds() {
    }
}
