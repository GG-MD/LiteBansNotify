package ru.ggmd.litebansnotify.managers;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import ru.ggmd.litebansnotify.Main;
import ru.ggmd.litebansnotify.config.LiteBansNotifyConfig;

import java.io.IOException;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;

public class TelegramManager {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final Main plugin;
    private final String botToken;
    private final String chatId;
    private final String messageThreadId;
    private final boolean enabled;
    private final OkHttpClient httpClient;

    public TelegramManager(@NotNull Main plugin) {
        this.plugin = plugin;
        LiteBansNotifyConfig config = plugin.getPluginConfig();
        this.botToken = config.getTelegramToken();
        this.chatId = config.getTelegramChatId();
        this.messageThreadId = config.getTelegramTheme();
        this.enabled = config.isTelegramConfigured();
        this.httpClient = buildHttpClient(config);
    }

    public void sendMessage(@NotNull String message) {
        if (!enabled) {
            plugin.getLogger().warning("Telegram не настроен или отключен");
            return;
        }

        if (message.trim().isEmpty()) {
            plugin.getLogger().warning("Попытка отправить пустое сообщение в Telegram");
            return;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                try {
                    sendTextMessage(message);
                } catch (Exception e) {
                    plugin.getLogger().severe("Ошибка при отправке сообщения в Telegram: " + e.getMessage());
                }
            }
        }.runTaskAsynchronously(plugin);
    }

    private void sendTextMessage(@NotNull String text) throws IOException {
        String apiUrl = "https://api.telegram.org/bot" + botToken + "/sendMessage";
        String jsonBody = buildJsonBody(text);

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(apiUrl)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                plugin.getLogger().info("Сообщение успешно отправлено в Telegram");
            } else {
                String responseBody = response.body() != null ? response.body().string() : "нет тела ответа";
                plugin.getLogger().severe("Ошибка при отправке сообщения в Telegram. Код: " +
                        response.code() + ", Ответ: " + responseBody);
            }
        }
    }

    private @NotNull String buildJsonBody(@NotNull String text) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        jsonBuilder.append("\"chat_id\":\"").append(escapeJson(chatId)).append("\",");
        jsonBuilder.append("\"text\":\"").append(escapeJson(text)).append("\",");
        jsonBuilder.append("\"parse_mode\":\"HTML\"");

        if (!messageThreadId.isEmpty()) {
            jsonBuilder.append(",\"message_thread_id\":").append(messageThreadId);
        }

        jsonBuilder.append("}");
        return jsonBuilder.toString();
    }

    private @NotNull String escapeJson(@NotNull String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private @NotNull OkHttpClient buildHttpClient(@NotNull LiteBansNotifyConfig config) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();

        if (config.isProxyConfigured()) {
            String proxyHost = config.getProxyHost();
            int proxyPort = config.getProxyPort();

            Proxy proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(proxyHost, proxyPort));
            builder.proxy(proxy);

            String username = config.getProxyUsername();
            if (!username.isEmpty()) {
                String password = config.getProxyPassword();
                Authenticator.setDefault(new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        if (getRequestingHost().equals(proxyHost) && getRequestingPort() == proxyPort) {
                            return new PasswordAuthentication(username, password.toCharArray());
                        }
                        return null;
                    }
                });
            }

            plugin.getLogger().info("Telegram используeт SOCKS5 прокси: " + proxyHost + ":" + proxyPort);
        }

        return builder.build();
    }
}
