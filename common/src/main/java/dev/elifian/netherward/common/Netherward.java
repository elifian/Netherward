package dev.elifian.netherward.common;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Netherward {
    public static final String MOD_ID = "netherward";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private Netherward() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}