package dev.elifian.netherward.common.config;

import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.Util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Map;

public final class NetherwardClientConfig {
    private static final Path FILE = Services.PLATFORM.configDirectory().resolve(Netherward.MOD_ID).resolve("netherward-client.json5");
    private static final long CHECK_INTERVAL_MILLIS = 1000L;
    private static final String DEFAULT_TEXT = """
            // Netherward client settings. Changes apply without a restart.
            {
                // Show the hell vision when crossing a Nether portal and a faint glimpse of it while you stand in one. When off, the vanilla loading screen is used.
                hellVision: true,
                // Replace the Nether portal sounds: an infernal hum while you stand in the portal, fading if you step out, and screams of the damned when it takes you.
                hellTravelSound: true,
                // Draw the infernal frame around compass and compass part tooltips.
                tooltipFrame: true,
                // Write the compass name in decoding runes, in its tooltip and above the hotbar.
                runeTitle: true
            }
            """;

    private static boolean hellVision = true;
    private static boolean hellTravelSound = true;
    private static boolean tooltipFrame = true;
    private static boolean runeTitle = true;
    private static long stamp = Long.MIN_VALUE;
    /** Starts one interval back so the first call reads the file; {@code Long.MIN_VALUE} would overflow the elapsed check and skip it forever. */
    private static long checkedAt = Util.getMillis() - CHECK_INTERVAL_MILLIS;

    private NetherwardClientConfig() {
    }

    public static void init() {
        if (Files.isRegularFile(FILE)) return;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, DEFAULT_TEXT, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            Netherward.LOGGER.warn("Cannot write {}", FILE, exception);
        }
    }

    public static boolean hellVision() {
        refresh();
        return hellVision;
    }

    public static boolean hellTravelSound() {
        refresh();
        return hellTravelSound;
    }

    public static boolean tooltipFrame() {
        refresh();
        return tooltipFrame;
    }

    public static boolean runeTitle() {
        refresh();
        return runeTitle;
    }

    private static void refresh() {
        long now = Util.getMillis();
        if (now - checkedAt < CHECK_INTERVAL_MILLIS) return;
        checkedAt = now;
        long current = stamp();
        if (current == stamp) return;
        stamp = current;
        read();
    }

    private static void read() {
        if (!Files.isRegularFile(FILE)) return;
        try {
            Map<String, Object> values = Json5.parse(Files.readString(FILE, StandardCharsets.UTF_8));
            if (values.get("hellVision") instanceof Boolean flag) hellVision = flag;
            if (values.get("hellTravelSound") instanceof Boolean flag) hellTravelSound = flag;
            if (values.get("tooltipFrame") instanceof Boolean flag) tooltipFrame = flag;
            if (values.get("runeTitle") instanceof Boolean flag) runeTitle = flag;
        } catch (IOException | RuntimeException exception) {
            Netherward.LOGGER.warn("Cannot read {}: {} - keeping the current settings", FILE, exception.getMessage());
        }
    }

    private static long stamp() {
        try {
            BasicFileAttributes attributes = Files.readAttributes(FILE, BasicFileAttributes.class);
            return attributes.lastModifiedTime().toMillis() * 31L + attributes.size();
        } catch (IOException exception) {
            return Long.MIN_VALUE;
        }
    }
}
