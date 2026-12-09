package dev.elifian.netherward.common.client.transition;

import com.mojang.blaze3d.platform.InputConstants;
import dev.elifian.netherward.common.config.NetherwardClientConfig;
import dev.elifian.netherward.common.gate.HellCrossings;
import dev.elifian.netherward.common.network.c2s.HellVisionCoveredC2SPacket;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;

public final class HellVision {
    private static final float COVER_START = 0.55F;
    private static final float COVER_FULL = 0.92F;
    private static final int ARRIVAL_HOLD_TICKS = HellCrossings.GRACE_TICKS + 20;
    private static final int HEARTBEAT_TICKS = 16;
    private static final float HEARTBEAT_DECAY = 0.32F;
    private static final int ARRIVAL_COVER_TICKS = 30;
    private static final int ARRIVAL_END_TICKS = 95;
    private static final int ENVELOPE_STEP_TICKS = 5;
    private static final float[] TRAVEL_ENVELOPE = {0.10F, 0.40F, 0.86F, 1.00F, 0.57F, 0.74F, 0.48F, 0.38F, 0.39F, 0.37F, 0.58F, 0.79F, 1.00F, 0.83F, 0.67F, 0.59F, 0.62F, 0.35F, 0.16F, 0.06F, 0.02F};
    private static final float GLIMPSE_STRENGTH = 0.3F;
    private static final float GLIMPSE_FLASH_CHANCE = 0.02F;

    private static boolean active;
    private static int windUpTicks;
    private static int ticks;
    private static int arrival;
    private static int hold;
    private static int sinceBeat;
    private static boolean reported;
    private static long startedAt;
    private static long seed;

    private HellVision() {
    }

    public static void begin(int windUp) {
        if (!NetherwardClientConfig.hellVision()) {
            Services.NETWORK.sendToServer(new HellVisionCoveredC2SPacket());
            return;
        }
        active = true;
        windUpTicks = Math.max(1, windUp);
        ticks = 0;
        arrival = -1;
        hold = ARRIVAL_HOLD_TICKS;
        sinceBeat = HEARTBEAT_TICKS;
        reported = false;
        startedAt = Util.getMillis();
        seed = startedAt * 0x9E3779B97F4A7C15L;
    }

    public static void arrive() {
        if (active) arrival = 0;
    }

    public static boolean visible() {
        return active || glimpse(1.0F) > 0.0F;
    }

    /** Nausea drives the same spin as a portal; without a portal around the player it is drink or poison, not the Nether calling. */
    public static float portalPresence(float partialTick) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.portalProcess == null && player.hasEffect(MobEffects.CONFUSION)) return 0.0F;
        return Mth.lerp(partialTick, player.oSpinningEffectIntensity, player.spinningEffectIntensity);
    }

    public static float strength(float partialTick) {
        float glimpse = glimpse(partialTick);
        if (!active) return glimpse;
        if (arrival >= 0) return Math.max(glimpse, Mth.clamp(1.0F - (arrival + partialTick - ARRIVAL_COVER_TICKS) / (ARRIVAL_END_TICKS - ARRIVAL_COVER_TICKS), 0.0F, 1.0F));
        float rise = Mth.clamp((ticks + partialTick) / windUpTicks, 0.0F, 1.0F);
        return Math.max(glimpse, rise * rise * (3.0F - 2.0F * rise));
    }

    public static float cover(float partialTick) {
        float swallow = Mth.clamp((strength(partialTick) - COVER_START) / (COVER_FULL - COVER_START), 0.0F, 1.0F);
        return swallow * swallow * (3.0F - 2.0F * swallow);
    }

    public static float flashChance(float partialTick) {
        if (!active) return GLIMPSE_FLASH_CHANCE * portalPresence(partialTick);
        if (arrival >= 0) return 0.04F + 0.5F * travelEnvelope(partialTick);
        float strength = strength(partialTick);
        return 0.04F + 0.42F * strength * strength;
    }

    public static float heartbeat(float partialTick) {
        if (!active) return 1.0F;
        if (arrival >= 0) return travelEnvelope(partialTick);
        return (float) Math.exp(-(sinceBeat + partialTick) * HEARTBEAT_DECAY);
    }

    public static float seconds() {
        return (Util.getMillis() - startedAt) / 1000.0F;
    }

    public static long seed() {
        return seed;
    }

    public static void tick() {
        if (!active) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (arrival >= 0) {
            if (arrival < ARRIVAL_COVER_TICKS || !isLoadingScreen(minecraft.screen)) arrival++;
            if (arrival >= ARRIVAL_END_TICKS) active = false;
            return;
        }
        if (hold > 0) hold--;
        if (ticks < windUpTicks) {
            ticks++;
        } else if (!reported) {
            reported = true;
            Services.NETWORK.sendToServer(new HellVisionCoveredC2SPacket());
        } else if (hold == 0) {
            arrival = 0;
        }
        beat(minecraft);
    }

    public static boolean coversScreen(Screen screen) {
        return active && isLoadingScreen(screen);
    }

    public static void holdCursor() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.mouseHandler.isMouseGrabbed() || !minecraft.isWindowActive()) return;
        InputConstants.grabOrReleaseMouse(minecraft.getWindow().getWindow(), InputConstants.CURSOR_DISABLED, minecraft.getWindow().getScreenWidth() / 2.0, minecraft.getWindow().getScreenHeight() / 2.0);
    }

    public static void forget() {
        active = false;
    }

    private static float glimpse(float partialTick) {
        return NetherwardClientConfig.hellVision() ? GLIMPSE_STRENGTH * portalPresence(partialTick) : 0.0F;
    }

    private static float travelEnvelope(float partialTick) {
        float position = (arrival + partialTick) / ENVELOPE_STEP_TICKS;
        int index = (int) position;
        if (index >= TRAVEL_ENVELOPE.length - 1) return 0.0F;
        return Mth.lerp(position - index, TRAVEL_ENVELOPE[index], TRAVEL_ENVELOPE[index + 1]);
    }

    private static void beat(Minecraft minecraft) {
        sinceBeat++;
        float strength = strength(0.0F);
        if (sinceBeat < HEARTBEAT_TICKS || strength < 0.15F) return;
        sinceBeat = 0;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.75F, 0.35F + 0.65F * strength));
    }

    private static boolean isLoadingScreen(Screen screen) {
        return screen instanceof ReceivingLevelScreen || screen instanceof ProgressScreen || screen instanceof LevelLoadingScreen;
    }
}
