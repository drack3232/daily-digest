package com.dailydigest.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Minimal Telegram Bot API client. The token is part of the URL, so never log request URLs. */
public class TelegramBot {
    private static final String API = "https://api.telegram.org";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String baseUrl;

    public TelegramBot(String token) {
        this(API, token);
    }

    TelegramBot(String api, String token) {
        if (!token.matches("\\d+:[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("TELEGRAM_BOT_TOKEN має неправильний формат");
        }
        this.baseUrl = api + "/bot" + token + "/";
    }

    public void sendMessage(String chatId, String text) throws IOException, InterruptedException {
        call("sendMessage", Map.of("chat_id", chatId, "text", text));
    }

    /** Ids of private chats that recently wrote to the bot. */
    public Set<String> findPrivateChatIds() throws IOException, InterruptedException {
        Set<String> ids = new LinkedHashSet<>();
        for (JsonNode update : call("getUpdates", Map.of())) {
            JsonNode chat = update.path("message").path("chat");
            if ("private".equals(chat.path("type").asText())) {
                ids.add(chat.path("id").asText());
            }
        }
        return ids;
    }

    private JsonNode call(String method, Map<String, String> params) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + method))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(params)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode body = mapper.readTree(response.body());
        if (!body.path("ok").asBoolean()) {
            throw new IOException("Telegram " + response.statusCode() + ": "
                    + body.path("description").asText("невідома помилка"));
        }
        return body.path("result");
    }
}
