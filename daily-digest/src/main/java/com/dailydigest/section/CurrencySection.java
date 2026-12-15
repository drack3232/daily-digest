package com.dailydigest.section;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


public class CurrencySection implements DigestSection{
    private static final String URL =
            "https://bank.gov.ua/NBUStatService/v1/statdirectory/exchange?json";

    private final HttpClient client = HttpClient.newHttpClient();
    @Override
    public String render() {
        try {
            // 1. Описуємо запит: куди (URI) і який метод (GET)
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                    .GET()
                    .build();

            // 2. Відправляємо запит і просимо віддати тіло відповіді як String
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // поки що просто повертаємо сирий JSON, щоб побачити, що прийшло
            return response.body();
        } catch (Exception e) {
            return "💱 Курс валют недоступний";
        }
    }
}