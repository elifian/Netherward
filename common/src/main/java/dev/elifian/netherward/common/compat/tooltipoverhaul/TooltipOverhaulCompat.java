package dev.elifian.netherward.common.compat.tooltipoverhaul;

import dev.elifian.netherward.common.platform.Services;

public final class TooltipOverhaulCompat {
    private static final boolean LOADED = Services.PLATFORM.isModLoaded("tooltipoverhaul");

    private TooltipOverhaulCompat() {
    }

    public static boolean isLoaded() {
        return LOADED;
    }
}
