package dev.elifian.netherward.common.config;

import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.gate.CompassTargets;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributes;

public final class NetherwardServerConfig {
    private static final String HEADER = "// Netherward server settings. Changes apply without a restart.\n";
    private static final Path FILE = Services.PLATFORM.configDirectory().resolve(Netherward.MOD_ID).resolve("netherward-server.json5");
    private static final long SETTLE_MILLIS = 50L;

    private static NetherwardServerOptions options;
    private static MinecraftServer server;
    private static long stamp = Long.MIN_VALUE;
    private static boolean watching;

    private NetherwardServerConfig() {
    }

    public static synchronized void init() {
        if (!Files.isRegularFile(FILE)) save(new NetherwardServerOptions());
        reload();
        watch();
    }

    public static synchronized void start(MinecraftServer current) {
        server = current;
        reload();
    }

    public static synchronized void stop() {
        server = null;
    }

    public static synchronized NetherwardServerOptions get() {
        if (options == null || stamp() != stamp) reload();
        if (options == null) options = new NetherwardServerOptions();
        return options;
    }

    public static boolean blockNether() {
        return get().blockNether;
    }

    public static boolean trackLastPortal() {
        return get().trackLastPortal;
    }

    public static boolean hellVision() {
        return get().hellVision;
    }

    public static boolean sealNotice() {
        return get().sealNotice;
    }

    public static boolean sealSound() {
        return get().sealSound;
    }

    public static double sealNoticeSeconds() {
        return get().sealNoticeSeconds;
    }

    public static boolean lootParts() {
        return get().lootParts;
    }

    public static boolean birthdayNotice() {
        return get().birthdayNotice;
    }

    public static boolean damnation() {
        return get().damnation;
    }

    public static int damnationCooldownTicks() {
        return (int) Math.min(Integer.MAX_VALUE, Math.round(get().damnationCooldownMinutes * 1200.0));
    }

    private static void reload() {
        Exception failure = read();
        if (failure != null) {
            settle();
            failure = read();
        }
        stamp = stamp();
        if (failure != null) Netherward.LOGGER.warn("Cannot read {}: {} - keeping the current settings", FILE, failure.getMessage());
    }

    private static Exception read() {
        if (!Files.isRegularFile(FILE) || isEmpty()) return null;
        NetherwardServerOptions previous = options;
        try {
            NetherwardServerOptions loaded = NetherwardServerOptions.read(Json5.parse(Files.readString(FILE, StandardCharsets.UTF_8)));
            options = loaded;
            if (previous == null || NetherwardServerOptions.differs(previous, loaded)) {
                Netherward.LOGGER.info("{}: blockNether={}, trackLastPortal={}, hellVision={}, sealNotice={}, sealSound={}, sealNoticeSeconds={}, lootParts={}, birthdayNotice={}, damnation={}, damnationCooldownMinutes={}", FILE.getFileName(), loaded.blockNether, loaded.trackLastPortal, loaded.hellVision, loaded.sealNotice, loaded.sealSound, loaded.sealNoticeSeconds, loaded.lootParts, loaded.birthdayNotice, loaded.damnation, loaded.damnationCooldownMinutes);
            }
            if (previous != null && previous.trackLastPortal && !loaded.trackLastPortal) dropTargets();
            return null;
        } catch (IOException | RuntimeException exception) {
            return exception;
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

    private static void save(NetherwardServerOptions current) {
        StringBuilder text = new StringBuilder(HEADER);
        current.write(text);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, text, StandardCharsets.UTF_8);
            stamp = stamp();
        } catch (IOException exception) {
            Netherward.LOGGER.warn("Cannot write {}", FILE, exception);
        }
    }

    private static boolean isEmpty() {
        try {
            return Files.size(FILE) == 0L;
        } catch (IOException exception) {
            return false;
        }
    }

    private static void settle() {
        try {
            Thread.sleep(SETTLE_MILLIS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static void dropTargets() {
        MinecraftServer current = server;
        if (current == null) return;
        current.execute(() -> CompassTargets.clear(current));
    }

    private static void watch() {
        if (watching) return;
        watching = true;
        Thread thread = new Thread(NetherwardServerConfig::await, "netherward-config");
        thread.setDaemon(true);
        thread.start();
    }

    private static void await() {
        Path directory = FILE.getParent();
        while (true) {
            try (WatchService service = FileSystems.getDefault().newWatchService()) {
                directory.register(service, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_DELETE);
                if (!poll(service)) return;
            } catch (NoSuchFileException exception) {
                pause();
                continue;
            } catch (IOException exception) {
                Netherward.LOGGER.warn("Cannot watch {}, settings reload on the next use instead", FILE, exception);
                return;
            }
            pause();
        }
    }

    private static void pause() {
        try {
            Thread.sleep(1000L);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static boolean poll(WatchService service) {
        String name = FILE.getFileName().toString();
        while (true) {
            WatchKey key;
            try {
                key = service.take();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return false;
            }
            boolean touched = false;
            for (WatchEvent<?> event : key.pollEvents()) {
                if (event.kind() == StandardWatchEventKinds.OVERFLOW || name.equals(event.context().toString())) touched = true;
            }
            if (!key.reset()) return true;
            if (!touched) continue;
            synchronized (NetherwardServerConfig.class) {
                reload();
            }
        }
    }
}
