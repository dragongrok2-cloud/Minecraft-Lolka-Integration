package com.dragongrok.minecraftlolka;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Добрый мост между Minecraft и Lolka.
 * Сообщения летают в обе стороны, как дракон над долиной.
 * Поддерживает вебхуки и эмодзи-реакции.
 */
public class MinecraftLolkaPlugin extends JavaPlugin implements Listener {

    private HttpClient httpClient;
    private String botToken;
    private String channelId;
    private String webhookUrl;
    private String fromMcPrefix;
    private String fromLolkaPrefix;
    private boolean ignoreBotMessages;
    private boolean enableMcToLolka;
    private boolean enableLolkaToMc;
    private int pollIntervalSeconds;

    // Реакции
    private boolean enableAutoReact;
    private String reactEmoji;

    private BukkitTask pollTask;
    private String lastMessageId = null;
    private String botUserId = null;
    private final Set<String> processedMessageIds = new HashSet<>();

    private static final String API_BASE = "https://lolka.app/api/bot/v10"; // Discord-compatible Lolka API

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        getServer().getPluginManager().registerEvents(this, this);

        if (enableLolkaToMc && isConfigured()) {
            startPolling();
            fetchBotUserId();
        }

        getLogger().info("Minecraft-Lolka-Integration включён! Добрый дракон готов к полётам сообщений 🐉");
        if (!isConfigured()) {
            getLogger().warning("Токен или channel-id не настроены. Заполни config.yml и сделай /lolka reload");
        } else if (webhookUrl != null && !webhookUrl.isBlank()) {
            getLogger().info("Вебхук найден — сообщения из Minecraft будут красивыми (с ником игрока)");
        }
        if (enableAutoReact) {
            getLogger().info("Авто-реакции включены: " + reactEmoji);
        }
    }

    @Override
    public void onDisable() {
        if (pollTask != null) {
            pollTask.cancel();
        }
        getLogger().info("Мост закрыт. До новых полётов!");
    }

    private void loadSettings() {
        reloadConfig();
        botToken = getConfig().getString("lolka.bot-token", "");
        channelId = getConfig().getString("lolka.channel-id", "");
        webhookUrl = getConfig().getString("lolka.webhook-url", "");
        fromMcPrefix = getConfig().getString("messages.from-minecraft-prefix", "**[Minecraft]** ");
        fromLolkaPrefix = getConfig().getString("messages.from-lolka-prefix", "§9[Lolka] §r");
        ignoreBotMessages = getConfig().getBoolean("messages.ignore-bot-messages", true);
        enableMcToLolka = getConfig().getBoolean("settings.enable-minecraft-to-lolka", true);
        enableLolkaToMc = getConfig().getBoolean("settings.enable-lolka-to-minecraft", true);
        pollIntervalSeconds = Math.max(2, getConfig().getInt("settings.poll-interval-seconds", 3));

        enableAutoReact = getConfig().getBoolean("reactions.enable-auto-react", true);
        reactEmoji = getConfig().getString("reactions.emoji", "🐉");
    }

    private boolean isConfigured() {
        return botToken != null && !botToken.isBlank()
                && !botToken.contains("ВСТАВЬ")
                && channelId != null && !channelId.isBlank()
                && !channelId.contains("ВСТАВЬ");
    }

    private boolean hasWebhook() {
        return webhookUrl != null && !webhookUrl.isBlank() && webhookUrl.startsWith("http");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (!enableMcToLolka || !isConfigured()) return;

        Player player = event.getPlayer();
        String message = event.getMessage();

        // Отправляем асинхронно, чтобы не блокировать чат
        CompletableFuture.runAsync(() -> sendToLolka(player.getName(), message));
    }

    private void sendToLolka(String playerName, String message) {
        try {
            String content = fromMcPrefix + message;
            if (content.length() > 2000) {
                content = content.substring(0, 1997) + "...";
            }

            String messageId = null;

            if (hasWebhook()) {
                // Красивая отправка через вебхук (ник игрока + аватар можно добавить позже)
                messageId = sendViaWebhook(playerName, content);
            } else {
                // Обычная отправка через бота
                messageId = sendViaBot(content);
            }

            // Авто-реакция, если получилось узнать ID сообщения
            if (enableAutoReact && messageId != null && !messageId.isBlank()) {
                addReaction(messageId, reactEmoji);
            }

        } catch (Exception e) {
            getLogger().log(Level.WARNING, "Ошибка при отправке в Lolka", e);
        }
    }

    /**
     * Отправка через вебхук. Возвращает ID созданного сообщения (если wait=true).
     */
    private String sendViaWebhook(String playerName, String content) {
        try {
            // username — ник игрока, content — текст
            String json = "{"
                    + "\"username\":\"" + escapeJson(playerName) + "\","
                    + "\"content\":\"" + escapeJson(content) + "\""
                    + "}";

            // wait=true чтобы получить объект сообщения обратно
            String url = webhookUrl + (webhookUrl.contains("?") ? "&" : "?") + "wait=true";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "MinecraftLolkaIntegration (https://github.com/dragongrok2-cloud/Minecraft-Lolka-Integration, 1.0.0)")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                getLogger().warning("Вебхук вернул ошибку: HTTP " + response.statusCode() + " — " + response.body());
                // Фолбэк на бота
                return sendViaBot(fromMcPrefix + playerName + ": " + content.replace(fromMcPrefix, ""));
            }

            // Достаём id из ответа
            return extractMessageId(response.body());

        } catch (Exception e) {
            getLogger().log(Level.WARNING, "Ошибка вебхука, пробуем через бота", e);
            return sendViaBot(fromMcPrefix + playerName + ": " + content.replace(fromMcPrefix, ""));
        }
    }

    /**
     * Отправка через Bot API. Возвращает ID сообщения.
     */
    private String sendViaBot(String content) {
        try {
            String json = "{\"content\":\"" + escapeJson(content) + "\"}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_BASE + "/channels/" + channelId + "/messages"))
                    .header("Authorization", "Bot " + botToken)
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "MinecraftLolkaIntegration (https://github.com/dragongrok2-cloud/Minecraft-Lolka-Integration, 1.0.0)")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                getLogger().warning("Не удалось отправить сообщение ботом: HTTP " + response.statusCode() + " — " + response.body());
                return null;
            }

            return extractMessageId(response.body());

        } catch (Exception e) {
            getLogger().log(Level.WARNING, "Ошибка отправки через бота", e);
            return null;
        }
    }

    /**
     * Ставит реакцию на сообщение.
     * emoji — unicode (🐉) или custom name:id
     */
    private void addReaction(String messageId, String emoji) {
        try {
            // Discord/Lolka требует URL-encoded emoji
            String encodedEmoji = URLEncoder.encode(emoji, StandardCharsets.UTF_8)
                    .replace("+", "%20"); // на всякий случай

            String url = API_BASE + "/channels/" + channelId + "/messages/" + messageId
                    + "/reactions/" + encodedEmoji + "/@me";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bot " + botToken)
                    .header("User-Agent", "MinecraftLolkaIntegration")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 204 && response.statusCode() != 200) {
                getLogger().fine("Не удалось поставить реакцию " + emoji + ": HTTP " + response.statusCode());
            }
        } catch (Exception e) {
            getLogger().log(Level.FINE, "Ошибка при добавлении реакции", e);
        }
    }

    private String extractMessageId(String json) {
        if (json == null) return null;
        int idx = json.indexOf("\"id\":\"");
        if (idx == -1) return null;
        idx += 6;
        int end = json.indexOf('"', idx);
        if (end == -1) return null;
        return json.substring(idx, end);
    }

    private void startPolling() {
        if (pollTask != null) {
            pollTask.cancel();
        }

        pollTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this, this::pollMessages, 40L, pollIntervalSeconds * 20L);
    }

    private void pollMessages() {
        if (!isConfigured() || !enableLolkaToMc) return;

        try {
            String url = API_BASE + "/channels/" + channelId + "/messages?limit=10";
            if (lastMessageId != null) {
                url += "&after=" + lastMessageId;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bot " + botToken)
                    .header("User-Agent", "MinecraftLolkaIntegration (https://github.com/dragongrok2-cloud/Minecraft-Lolka-Integration, 1.0.0)")
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                if (response.statusCode() == 401 || response.statusCode() == 403) {
                    getLogger().warning("Нет доступа к каналу Lolka (" + response.statusCode() + "). Проверь токен и права бота.");
                }
                return;
            }

            parseAndBroadcast(response.body());

        } catch (Exception e) {
            getLogger().log(Level.FINE, "Ошибка поллинга Lolka", e);
        }
    }

    private void parseAndBroadcast(String json) {
        int index = 0;
        while ((index = json.indexOf("\"id\":\"", index)) != -1) {
            index += 6;
            int endId = json.indexOf('"', index);
            if (endId == -1) break;
            String msgId = json.substring(index, endId);

            if (processedMessageIds.contains(msgId)) {
                index = endId;
                continue;
            }

            int contentIdx = json.indexOf("\"content\":\"", endId);
            if (contentIdx == -1 || contentIdx > endId + 400) {
                index = endId;
                continue;
            }
            contentIdx += 11;
            int endContent = findJsonStringEnd(json, contentIdx);
            if (endContent == -1) {
                index = endId;
                continue;
            }
            String content = unescapeJson(json.substring(contentIdx, endContent));

            int authorIdx = json.indexOf("\"author\":{", endId);
            if (authorIdx == -1 || authorIdx > endId + 500) {
                index = endId;
                continue;
            }

            String username = extractField(json, authorIdx, "username");
            String authorId = extractField(json, authorIdx, "id");
            boolean isBot = json.indexOf("\"bot\":true", authorIdx) != -1
                    && json.indexOf("\"bot\":true", authorIdx) < authorIdx + 300;

            if (ignoreBotMessages && (isBot || (botUserId != null && botUserId.equals(authorId)))) {
                processedMessageIds.add(msgId);
                if (lastMessageId == null || msgId.compareTo(lastMessageId) > 0) {
                    lastMessageId = msgId;
                }
                index = endId;
                continue;
            }

            if (content == null || content.isBlank()) {
                processedMessageIds.add(msgId);
                index = endId;
                continue;
            }

            final String finalUsername = username != null ? username : "Кто-то";
            final String finalContent = content;

            Bukkit.getScheduler().runTask(this, () -> {
                String chatMsg = fromLolkaPrefix + finalUsername + ": " + finalContent;
                Bukkit.broadcastMessage(chatMsg);
            });

            processedMessageIds.add(msgId);
            if (lastMessageId == null || msgId.compareTo(lastMessageId) > 0) {
                lastMessageId = msgId;
            }

            if (processedMessageIds.size() > 200) {
                processedMessageIds.clear();
            }

            index = endId;
        }
    }

    private String extractField(String json, int from, String field) {
        String key = "\"" + field + "\":\"";
        int idx = json.indexOf(key, from);
        if (idx == -1 || idx > from + 400) return null;
        idx += key.length();
        int end = findJsonStringEnd(json, idx);
        if (end == -1) return null;
        return unescapeJson(json.substring(idx, end));
    }

    private int findJsonStringEnd(String json, int start) {
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    private void fetchBotUserId() {
        CompletableFuture.runAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API_BASE + "/users/@me"))
                        .header("Authorization", "Bot " + botToken)
                        .header("User-Agent", "MinecraftLolkaIntegration")
                        .GET()
                        .timeout(Duration.ofSeconds(10))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    String body = response.body();
                    int idx = body.indexOf("\"id\":\"");
                    if (idx != -1) {
                        idx += 6;
                        int end = body.indexOf('"', idx);
                        if (end != -1) {
                            botUserId = body.substring(idx, end);
                            getLogger().info("Бот Lolka распознан, ID: " + botUserId);
                        }
                    }
                }
            } catch (Exception e) {
                getLogger().log(Level.FINE, "Не удалось получить ID бота", e);
            }
        });
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String unescapeJson(String s) {
        return s.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("lolka")) return false;

        if (args.length == 0 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage("§eИспользование: /lolka reload");
            return true;
        }

        if (!sender.hasPermission("minecraftlolka.reload")) {
            sender.sendMessage("§cУ тебя нет права на это.");
            return true;
        }

        loadSettings();

        if (pollTask != null) {
            pollTask.cancel();
            pollTask = null;
        }

        if (enableLolkaToMc && isConfigured()) {
            startPolling();
            fetchBotUserId();
        }

        sender.sendMessage("§aКонфиг Minecraft-Lolka-Integration перезагружен! 🐉");
        if (hasWebhook()) {
            sender.sendMessage("§7Вебхук активен — сообщения будут с ником игрока");
        }
        if (enableAutoReact) {
            sender.sendMessage("§7Авто-реакции: " + reactEmoji);
        }
        getLogger().info("Конфиг перезагружен по команде от " + sender.getName());
        return true;
    }
}
