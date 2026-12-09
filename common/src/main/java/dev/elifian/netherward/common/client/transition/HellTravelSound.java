package dev.elifian.netherward.common.client.transition;

import dev.elifian.netherward.common.config.NetherwardClientConfig;
import dev.elifian.netherward.common.init.NetherwardSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class HellTravelSound {
    private static final float PORTAL_VOLUME = 0.5F;
    private static final float TRAVEL_VOLUME = 0.6F;
    private static final int CROSSFADE_TICKS = 30;

    private static PortalHum portal;
    private static SoundInstance travel;
    private static Stage stage = Stage.NONE;

    private HellTravelSound() {
    }

    public static boolean replacePortalTrigger() {
        if (!NetherwardClientConfig.hellTravelSound()) return false;
        if (playing(portal)) return true;
        portal = new PortalHum();
        Minecraft.getInstance().getSoundManager().play(portal);
        return true;
    }

    public static void leave(ReceivingLevelScreen.Reason reason) {
        stage = reason == ReceivingLevelScreen.Reason.NETHER_PORTAL && NetherwardClientConfig.hellTravelSound() ? Stage.LEAVING : Stage.NONE;
    }

    public static void arrive() {
        if (stage != Stage.LEAVING) return;
        stage = Stage.ARRIVED;
        if (portal != null) portal.fadeOut();
        portal = null;
    }

    public static boolean crossing() {
        return stage == Stage.LEAVING;
    }

    public static boolean keeps(SoundInstance sound) {
        return sound == portal || sound == travel || sound.getLocation().equals(SoundEvents.WARDEN_HEARTBEAT.getLocation());
    }

    /** The portal travel level event follows the respawn only for portal transitions, so commands and other teleports stay silent. */
    public static boolean replacePortalTravel() {
        if (stage != Stage.ARRIVED) return false;
        stage = Stage.NONE;
        travel = SimpleSoundInstance.forLocalAmbience(NetherwardSounds.HELL_TRAVEL, 1.0F, TRAVEL_VOLUME);
        Minecraft.getInstance().getSoundManager().play(travel);
        return true;
    }

    private static boolean playing(SoundInstance sound) {
        return sound != null && Minecraft.getInstance().getSoundManager().isActive(sound);
    }

    private enum Stage {
        NONE,
        LEAVING,
        ARRIVED
    }

    private static final class PortalHum extends AbstractTickableSoundInstance {
        private int fadeOutTicks;

        private PortalHum() {
            super(NetherwardSounds.HELL_PORTAL, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            this.volume = 0.0F;
            this.looping = true;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }

        private void fadeOut() {
            this.fadeOutTicks = CROSSFADE_TICKS;
        }

        @Override
        public void tick() {
            if (this.fadeOutTicks > 0) {
                this.volume -= PORTAL_VOLUME / CROSSFADE_TICKS;
                if (this.volume <= 0.0F) this.stop();
                return;
            }
            float presence = HellVision.portalPresence(1.0F);
            this.volume = PORTAL_VOLUME * presence;
            if (presence <= 0.0F) this.stop();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }
}
