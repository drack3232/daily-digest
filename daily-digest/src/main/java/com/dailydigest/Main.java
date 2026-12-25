package com.dailydigest;

import com.dailydigest.section.CurrencySection;
import com.dailydigest.section.DigestSection;
import com.dailydigest.section.WeatherSection;
import com.dailydigest.telegram.TelegramBot;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        List<DigestSection> sections = List.of(new CurrencySection(), new WeatherSection());
        String digest = sections.stream()
                .map(DigestSection::render)
                .collect(Collectors.joining("\n\n"));
        System.out.println(digest);

        String token = System.getenv("TELEGRAM_BOT_TOKEN");
        String chatId = System.getenv("TELEGRAM_CHAT_ID");
        if (token == null || token.isBlank()) {
            System.out.println("TELEGRAM_BOT_TOKEN не задано, у Telegram не надсилаю.");
            return;
        }

        try {
            TelegramBot bot = new TelegramBot(token.strip());
            if (chatId == null || chatId.isBlank()) {
                Set<String> ids = bot.findPrivateChatIds();
                System.out.println(ids.isEmpty()
                        ? "Напиши своєму боту /start і запусти програму ще раз."
                        : "Задай TELEGRAM_CHAT_ID. Чати, що писали боту: " + ids);
                return;
            }
            bot.sendMessage(chatId.strip(), digest);
            System.out.println("Дайджест надіслано в Telegram.");
        } catch (java.io.IOException | IllegalArgumentException e) {
            System.err.println("Не вдалося надіслати в Telegram: " + e.getMessage());
            System.exit(1);
        }
    }
}
