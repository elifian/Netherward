package dev.elifian.netherward.fabric;

import dev.elifian.netherward.common.NetherwardServer;
import dev.elifian.netherward.common.damnation.DamnationCommands;
import dev.elifian.netherward.common.init.NetherwardBootstrap;
import dev.elifian.netherward.common.loot.CompassPartLoot;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.level.storage.loot.LootPool;

public final class NetherwardFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NetherwardBootstrap.initCommon();
        NetherwardFabricCreativeTab.register();
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            if (!source.isBuiltin()) return;
            LootPool.Builder pool = CompassPartLoot.pool(key.location());
            if (pool != null) table.withPool(pool);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(NetherwardServer::start);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> NetherwardServer.stop());
        ServerTickEvents.END_SERVER_TICK.register(NetherwardServer::tick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, selection) -> DamnationCommands.register(dispatcher));
        EntityTrackingEvents.START_TRACKING.register((target, viewer) -> NetherwardServer.startSeeing(viewer, target));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> NetherwardServer.join(handler.player));
    }
}
