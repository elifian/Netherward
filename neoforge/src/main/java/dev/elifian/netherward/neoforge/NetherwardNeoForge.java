package dev.elifian.netherward.neoforge;

import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.init.NetherwardBootstrap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(value = Netherward.MOD_ID)
public final class NetherwardNeoForge {
    public NetherwardNeoForge(IEventBus modEventBus) {
        NeoForgeRegistrationHelper.bind(modEventBus);
        NeoForgeNetworkHelper.bind(modEventBus);
        NetherwardBootstrap.initCommon();
        NetherwardNeoForgeEvents.register();
        NetherwardNeoForgeCreativeTab.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) NetherwardNeoForgeClient.init(modEventBus);
    }
}
