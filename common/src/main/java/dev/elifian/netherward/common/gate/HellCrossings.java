package dev.elifian.netherward.common.gate;

import dev.elifian.netherward.common.network.s2c.HellVisionStartS2CPacket;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class HellCrossings {
    public static final int WIND_UP_TICKS = 32;
    public static final int GRACE_TICKS = 100;

    private static final Map<UUID, Crossing> PENDING = new HashMap<>();
    private static final Set<UUID> CROSSING = new HashSet<>();

    private HellCrossings() {
    }

    public static void begin(ServerPlayer player, Runnable travel) {
        if (PENDING.containsKey(player.getUUID())) return;
        PENDING.put(player.getUUID(), new Crossing(travel, player.server.getTickCount() + WIND_UP_TICKS + GRACE_TICKS));
        Services.NETWORK.sendToPlayer(player, new HellVisionStartS2CPacket(WIND_UP_TICKS));
    }

    public static boolean isCrossing(ServerPlayer player) {
        return CROSSING.contains(player.getUUID());
    }

    public static void complete(ServerPlayer player) {
        Crossing crossing = PENDING.remove(player.getUUID());
        if (crossing == null || player.isRemoved()) return;
        CROSSING.add(player.getUUID());
        try {
            crossing.travel().run();
        } finally {
            CROSSING.remove(player.getUUID());
        }
    }

    public static void tick(MinecraftServer server) {
        if (PENDING.isEmpty()) return;
        List<UUID> expired = PENDING.entrySet().stream().filter(entry -> server.getTickCount() >= entry.getValue().deadline()).map(Map.Entry::getKey).toList();
        for (UUID id : expired) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null) complete(player);
            else PENDING.remove(id);
        }
    }

    public static void clear() {
        PENDING.clear();
        CROSSING.clear();
    }

    private record Crossing(Runnable travel, int deadline) {
    }
}
