package ru.ggmd.litebansnotify.config;

import lombok.experimental.UtilityClass;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class ConfigMigrator {

    private static final int CONFIG_VERSION = 1;

    public void migrate(JavaPlugin plugin) {
        plugin.reloadConfig();
        int currentVersion = plugin.getConfig().getInt("config-version", 0);

        if (currentVersion >= CONFIG_VERSION) {
            return;
        }

        File configFile = new File(plugin.getDataFolder(), "config.yml");

        try {
            List<String> lines = new ArrayList<>(
                    Files.readAllLines(configFile.toPath(), StandardCharsets.UTF_8));

            if (currentVersion < 1) {
                migrateToV1(lines);
            }

            updateConfigVersion(lines);

            Files.write(configFile.toPath(), lines, StandardCharsets.UTF_8);
            plugin.reloadConfig();
            plugin.getLogger().info("Конфигурация обновлена до версии " + CONFIG_VERSION);
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка при миграции конфигурации: " + e.getMessage());
        }
    }

    private void migrateToV1(List<String> lines) {
        if (findLineIndex(lines, "proxy:") != -1) {
            return;
        }

        int insertIndex = findLineIndex(lines, "messages:");
        if (insertIndex == -1) {
            insertIndex = lines.size();
        }

        lines.add(insertIndex, "# SOCKS5 прокси для отправки сообщений в Telegram.");
        lines.add(insertIndex + 1, "# Используйте, если Telegram заблокирован или замедлен в вашем регионе.");
        lines.add(insertIndex + 2, "proxy:");
        lines.add(insertIndex + 3, "  enable: false");
        lines.add(insertIndex + 4, "  host: \"127.0.0.1\"");
        lines.add(insertIndex + 5, "  port: 1080");
        lines.add(insertIndex + 6, "  username: \"\"");
        lines.add(insertIndex + 7, "  password: \"\"");
        lines.add(insertIndex + 8, "");
    }

    private void updateConfigVersion(List<String> lines) {
        int versionLineIndex = findLineIndex(lines, "config-version:");
        if (versionLineIndex != -1) {
            lines.set(versionLineIndex, "config-version: " + CONFIG_VERSION);
        } else {
            lines.add(0, "# НЕ ИЗМЕНЯЙТЕ ЭТО ЗНАЧЕНИЕ! ИСПОЛЬЗУЕТСЯ ДЛЯ АВТОМАТИЧЕСКОГО ОБНОВЛЕНИЯ КОНФИГУРАЦИИ.");
            lines.add(1, "config-version: " + CONFIG_VERSION);
            lines.add(2, "");
        }
    }

    private int findLineIndex(List<String> lines, String prefix) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(prefix)) {
                return i;
            }
        }
        return -1;
    }
}
