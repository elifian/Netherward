package dev.elifian.netherward.common.birthday;

import dev.elifian.netherward.common.config.NetherwardServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.util.Map;

public final class DeveloperBirthdays {
    public static final String MESSAGE = "message.netherward.birthday";

    private static final Map<MonthDay, String> DEVELOPERS = Map.of(MonthDay.of(Month.MAY, 15), "Pelemeshek", MonthDay.of(Month.OCTOBER, 30), "Elifian");
    private static final String FILE_NAME = "netherward/birthdays.json";

    private static BirthdayBook book;

    private DeveloperBirthdays() {
    }

    public static void start(MinecraftServer server) {
        book = new BirthdayBook(server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME));
    }

    public static void stop() {
        book = null;
    }

    public static void greet(ServerPlayer player) {
        if (book == null || !NetherwardServerConfig.birthdayNotice()) return;
        LocalDate today = LocalDate.now();
        String developer = DEVELOPERS.get(MonthDay.from(today));
        if (developer == null || !book.markShown(player.getUUID(), today)) return;
        player.displayClientMessage(Component.translatable(MESSAGE, developer).withStyle(ChatFormatting.GOLD), true);
    }
}
