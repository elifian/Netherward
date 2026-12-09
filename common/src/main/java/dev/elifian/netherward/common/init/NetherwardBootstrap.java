package dev.elifian.netherward.common.init;

import dev.elifian.netherward.common.config.NetherwardServerConfig;

public final class NetherwardBootstrap {
    private NetherwardBootstrap() {
    }

    public static void initCommon() {
        NetherwardItems.init();
        NetherwardComponents.init();
        NetherwardNetwork.init();
        NetherwardServerConfig.init();
    }
}
