package dev.elifian.netherward.common.mixin.transition.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.elifian.netherward.common.client.transition.HellTravelSound;
import java.util.List;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SoundManager.class)
abstract class SoundManagerMixin {
    @Shadow
    @Final
    private SoundEngine soundEngine;

    @WrapMethod(method = "stop()V")
    private void netherward$keepCrossingSounds(Operation<Void> original) {
        if (!HellTravelSound.crossing()) {
            original.call();
            return;
        }
        SoundEngineAccessor engine = (SoundEngineAccessor) this.soundEngine;
        engine.netherward$queuedSounds().keySet().removeIf(sound -> !HellTravelSound.keeps(sound));
        for (SoundInstance sound : List.copyOf(engine.netherward$instanceToChannel().keySet())) {
            if (!HellTravelSound.keeps(sound)) this.soundEngine.stop(sound);
        }
    }
}
