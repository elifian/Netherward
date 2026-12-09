package dev.elifian.netherward.common.platform.services;

import java.nio.file.Path;

public interface PlatformHelper {
    Path configDirectory();

    boolean isModLoaded(String modId);
}
