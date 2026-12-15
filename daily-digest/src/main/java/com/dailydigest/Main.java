package com.dailydigest;

import com.dailydigest.section.CurrencySection;
import com.dailydigest.section.DigestSection;

public class Main {
    public static void main(String[] args) {
DigestSection currency = new CurrencySection();
        System.out.println(currency.render());

    }
}