package com.dailydigest.section;

import com.dailydigest.model.NbuRate;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;


public class CurrencySection implements DigestSection{
    private static final String URL =
            "https://bank.gov.ua/NBUStatService/v1/statdirectory/exchange?json";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    @Override
    public String render() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            List<NbuRate> rates = mapper.readValue(response.body(), new TypeReference<List<NbuRate>>(){
            });
            double usd = findRate(rates, "USD");
            double eur = findRate(rates, "EUR");
            return String.format("💵 USD: %.2f | 💶 EUR: %.2f", usd, eur);        } catch (Exception e) {
            return "Курс валют недоступний";
        }
    }

   private double findRate(List<NbuRate> rates, String cc){
return rates.stream()
        .filter(m -> m.cc().equals(cc))
        .findFirst()
        .map(r ->r.rate())
        .orElseThrow(() -> new NoSuchElementException("Currency not found " + cc));
   }
}