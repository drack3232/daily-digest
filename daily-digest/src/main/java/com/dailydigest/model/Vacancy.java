package com.dailydigest.model;

import java.time.Instant;

public record Vacancy(String title, String link, Instant published) {
}
