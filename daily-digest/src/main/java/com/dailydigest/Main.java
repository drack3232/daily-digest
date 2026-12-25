package com.dailydigest;

import com.dailydigest.section.CurrencySection;
import com.dailydigest.section.DigestSection;
import com.dailydigest.section.VacancySection;
import com.dailydigest.section.WeatherSection;
import com.dailydigest.telegram.TelegramBot;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {
    private static final Path CONFIG = Path.of("telegram.properties");

    public static void main(String[] args) throws InterruptedException {
        List<DigestSection> sections = List.of(new CurrencySection(), new WeatherSection(), new VacancySection("Java"));
        String digest = sections.stream()
                .map(DigestSection::render)
                .collect(Collectors.joining("\n\n"));
        System.out.println(digest);

        try {
            Properties config = loadConfig();
            String token = setting("TELEGRAM_BOT_TOKEN", config, "token");
            String chatId = setting("TELEGRAM_CHAT_ID", config, "chatId");
            if (token.isEmpty()) {
                System.out.println("Токен не задано. Встав його у файл " + CONFIG.toAbsolutePath());
                return;
            }

            TelegramBot bot = new TelegramBot(token);
            if (chatId.isEmpty()) {
                Set<String> ids = bot.findPrivateChatIds();
                if (ids.isEmpty()) {
                    System.out.println("Напиши своєму боту /start і запусти програму ще раз.");
                    return;
                }
                if (ids.size() > 1) {
                    System.out.println("Боту писали кілька людей, впиши свій chatId у " + CONFIG + ": " + ids);
                    return;
                }
                chatId = ids.iterator().next();
                System.out.println("Твій chatId: " + chatId + ". Впиши його у " + CONFIG + ", щоб не шукати щоразу.");
            }
            bot.sendMessage(chatId, digest);
            System.out.println("Дайджест надіслано в Telegram.");
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Не вдалося надіслати в Telegram: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Properties loadConfig() throws IOException {
        Properties config = new Properties();
        if (Files.exists(CONFIG)) {
            try (Reader reader = Files.newBufferedReader(CONFIG)) {
                config.load(reader);
            }
        }
        return config;
    }

    /** Environment variable first, then telegram.properties. */
    private static String setting(String env, Properties config, String key) {
        String value = System.getenv(env);
        return value == null || value.isBlank() ? config.getProperty(key, "").strip() : value.strip();
    }
}
