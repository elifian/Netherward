package dev.elifian.netherward.common.birthday;

import dev.elifian.netherward.common.config.Json5;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

final class BirthdayBook {
    private final Path file;
    private final Map<UUID, LocalDate> shown = new LinkedHashMap<>();
    private boolean loaded;

    BirthdayBook(Path file) {
        this.file = file;
    }

    boolean markShown(UUID player, LocalDate day) {
        load();
        if (day.equals(this.shown.get(player))) return false;
        this.shown.put(player, day);
        save();
        return true;
    }

    private void load() {
        if (this.loaded) return;
        this.loaded = true;
        if (!Files.isRegularFile(this.file)) return;
        try {
            for (Map.Entry<String, Object> entry : Json5.parse(Files.readString(this.file, StandardCharsets.UTF_8)).entrySet()) {
                if (entry.getValue() instanceof String text) put(entry.getKey(), text);
            }
        } catch (IOException | RuntimeException exception) {
            this.shown.clear();
        }
    }

    private void put(String player, String day) {
        try {
            this.shown.put(UUID.fromString(player), LocalDate.parse(day));
        } catch (IllegalArgumentException ignored) {
        }
    }

    private void save() {
        StringBuilder text = new StringBuilder("{");
        for (Map.Entry<UUID, LocalDate> entry : this.shown.entrySet()) text.append("\n    \"").append(entry.getKey()).append("\": \"").append(entry.getValue()).append("\",");
        if (text.length() > 1) text.setLength(text.length() - 1);
        text.append(this.shown.isEmpty() ? "}" : "\n}");
        try {
            Files.createDirectories(this.file.getParent());
            Files.writeString(this.file, text, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
