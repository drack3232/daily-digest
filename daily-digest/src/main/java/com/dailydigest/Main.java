package com.dailydigest;

import com.dailydigest.section.CurrencySection;
import com.dailydigest.section.DigestSection;
import com.dailydigest.section.WeatherSection;

public class Main {
    public static void main(String[] args) {
DigestSection currency = new CurrencySection();
DigestSection weather = new WeatherSection();

        System.out.println(currency.render());
        System.out.println(weather.render());
    }
}