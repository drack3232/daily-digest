package com.dailydigest.section;

import com.dailydigest.model.WeatherResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WeatherSection implements DigestSection {
    private static final String URL = "https://api.open-meteo.com/v1/forecast?latitude=49.84&longitude=24.03&current=temperature_2m,weather_code&timezone=Europe/Kyiv";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String render() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL)).GET().build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            WeatherResponse mateo = mapper.readValue(response.body(), WeatherResponse.class);
            double temperature = mateo.current().temperature();
            int weatherCode = mateo.current().weatherCode();
            return """
🌤 Львів
Температура: %.1f°C
Стан: %s
""".formatted(temperature, describe(weatherCode));
        } catch (Exception e) {
            return "Погода не доступна ";
        }
    }

    private String describe(int code) {
        return switch (code) {
            case 0 -> "☀\uFE0F Ясно";
            case 1, 2, 3-> "☁\uFE0F Хмарно";
            case 45, 46, 47, 48 -> "\uD83C\uDF2B Туман";
            case 51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82-> "\uD83C\uDF27 Дощ";
            case 71, 73, 75, 77, 85, 86-> "❄\uFE0F Сніг";
            case  95, 96, 99 -> "⛈ Гроза";
            default -> "....";
        };
    }
}
