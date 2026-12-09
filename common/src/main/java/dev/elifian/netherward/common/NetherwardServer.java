package dev.elifian.netherward.common;

import dev.elifian.netherward.common.birthday.DeveloperBirthdays;
import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.damnation.Damnations;
import dev.elifian.netherward.common.gate.CompassTargets;
import dev.elifian.netherward.common.gate.HellCrossings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class NetherwardServer {
    private NetherwardServer() {
    }

    public static void start(MinecraftServer server) {
        NetherwardServerConfig.start(server);
        DeveloperBirthdays.start(server);
    }

    public static void stop() {
        NetherwardServerConfig.stop();
        DeveloperBirthdays.stop();
        HellCrossings.clear();
        Damnations.clear();
    }

    public static void tick(MinecraftServer server) {
        HellCrossings.tick(server);
        Damnations.tick(server);
    }

    public static void startSeeing(ServerPlayer viewer, Entity target) {
        Damnations.seen(viewer, target);
    }

    public static void join(ServerPlayer player) {
        if (!NetherwardServerConfig.trackLastPortal()) CompassTargets.clear(player);
        Damnations.join(player);
        DeveloperBirthdays.greet(player);
    }
}
