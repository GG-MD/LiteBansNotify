package ru.ggmd.litebansnotify.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import ru.ggmd.litebansnotify.Main;

import java.util.Collections;
import java.util.List;

@Getter
public class LiteBansNotifyConfig {

    private final Main plugin;

    private final String patternTime;
    private final boolean telegramEnabled;
    private final String telegramToken;
    private final String telegramChatId;
    private final String telegramTheme;
    private final String nonePlayer;
    private final String noneTime;
    private final List<String> kickMessage;
    private final List<String> banMessage;
    private final List<String> muteMessage;
    private final List<String> warnMessage;
    private final List<String> unbanMessage;
    private final List<String> unmuteMessage;
    private final List<String> unwarnMessage;

    private final boolean proxyEnabled;
    private final String proxyHost;
    private final int proxyPort;
    private final String proxyUsername;
    private final String proxyPassword;

    public LiteBansNotifyConfig(@NotNull Main plugin) {
        this.plugin = plugin;

        this.patternTime = plugin.getConfig().getString("patternTime", "dd-MM-yy HH:mm");

        ConfigurationSection telegramSection = plugin.getConfig().getConfigurationSection("telegram");
        if (telegramSection != null) {
            this.telegramEnabled = telegramSection.getBoolean("enable", false);
            this.telegramToken = telegramSection.getString("token", "");
            this.telegramChatId = telegramSection.getString("id", "");
            this.telegramTheme = telegramSection.getString("theme", "");
        } else {
            this.telegramEnabled = false;
            this.telegramToken = "";
            this.telegramChatId = "";
            this.telegramTheme = "";
        }

        ConfigurationSection messagesSection = plugin.getConfig().getConfigurationSection("messages");
        if (messagesSection != null) {
            this.nonePlayer = messagesSection.getString("nonePlayer", "❓ Неизвестно");
            this.noneTime = messagesSection.getString("noneTime", "⏳ Навсегда");
            this.kickMessage = messagesSection.getStringList("kick");
            this.banMessage = messagesSection.getStringList("ban");
            this.muteMessage = messagesSection.getStringList("mute");
            this.warnMessage = messagesSection.getStringList("warn");
            this.unbanMessage = messagesSection.getStringList("unban");
            this.unmuteMessage = messagesSection.getStringList("unmute");
            this.unwarnMessage = messagesSection.getStringList("unwarn");
        } else {
            this.nonePlayer = "❓ Неизвестно";
            this.noneTime = "⏳ Навсегда";
            this.kickMessage = Collections.emptyList();
            this.banMessage = Collections.emptyList();
            this.muteMessage = Collections.emptyList();
            this.warnMessage = Collections.emptyList();
            this.unbanMessage = Collections.emptyList();
            this.unmuteMessage = Collections.emptyList();
            this.unwarnMessage = Collections.emptyList();
        }

        ConfigurationSection proxySection = plugin.getConfig().getConfigurationSection("proxy");
        if (proxySection != null) {
            this.proxyEnabled = proxySection.getBoolean("enable", false);
            this.proxyHost = proxySection.getString("host", "127.0.0.1");
            this.proxyPort = proxySection.getInt("port", 1080);
            this.proxyUsername = proxySection.getString("username", "");
            this.proxyPassword = proxySection.getString("password", "");
        } else {
            this.proxyEnabled = false;
            this.proxyHost = "127.0.0.1";
            this.proxyPort = 1080;
            this.proxyUsername = "";
            this.proxyPassword = "";
        }
    }

    public boolean isTelegramConfigured() {
        return telegramEnabled &&
               !telegramToken.isEmpty() &&
               !telegramToken.equals("TOKEN_BOT_API") &&
               !telegramChatId.isEmpty();
    }

    public boolean isProxyConfigured() {
        return proxyEnabled && !proxyHost.isEmpty();
    }
}
