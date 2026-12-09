package dev.elifian.netherward.common.platform;

import dev.elifian.netherward.common.platform.services.AccessoryHelper;
import dev.elifian.netherward.common.platform.services.NetworkHelper;
import dev.elifian.netherward.common.platform.services.PlatformHelper;
import dev.elifian.netherward.common.platform.services.RegistrationHelper;

import java.util.ServiceLoader;

public final class Services {
    public static final PlatformHelper PLATFORM = load(PlatformHelper.class);
    public static final RegistrationHelper REGISTRATION = load(RegistrationHelper.class);
    public static final AccessoryHelper ACCESSORIES = load(AccessoryHelper.class);
    public static final NetworkHelper NETWORK = load(NetworkHelper.class);

    private Services() {
    }

    private static <T> T load(Class<T> serviceClass) {
        return ServiceLoader.load(serviceClass).findFirst().orElseThrow(() -> new IllegalStateException("No Netherward platform implementation found for " + serviceClass.getName()));
    }
}
