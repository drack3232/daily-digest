package com.dailydigest.section;

import com.dailydigest.model.Vacancy;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Entry-level vacancies: the recent list in the morning, only new ones in the evening. */
public class VacancySection implements DigestSection {
    private static final String DOU = "https://jobs.dou.ua/vacancies/feeds/?exp=0-1&category=";
    private static final String DJINNI = "https://djinni.co/jobs/rss/?exp_level=no_exp&primary_keyword=";

    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");
    // Same times as the schedule in .github/workflows/daily-digest.yml
    private static final LocalTime MORNING = LocalTime.of(7, 57);
    private static final LocalTime EVENING = LocalTime.of(20, 57);
    private static final int MORNING_ENDS_AT = 14;
    private static final Duration MAX_AGE = Duration.ofDays(14);
    private static final int LIMIT = 5;

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final String category;
    private final Clock clock;

    /** @param category a category that both DOU and Djinni use, for example "Java" */
    public VacancySection(String category) {
        this(category, Clock.system(KYIV));
    }

    VacancySection(String category, Clock clock) {
        this.category = category;
        this.clock = clock;
    }

    @Override
    public String render() {
        List<Vacancy> vacancies = new ArrayList<>();
        int failed = 0;
        for (String feed : List.of(DOU, DJINNI)) {
            try {
                vacancies.addAll(fetch(feed + URLEncoder.encode(category, StandardCharsets.UTF_8)));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "Вакансії недоступні";
            } catch (Exception e) {
                failed++;
                System.err.println("Не вдалося завантажити вакансії з " + URI.create(feed).getHost() + ": " + e);
            }
        }
        return failed == 2 ? "Вакансії недоступні" : format(vacancies);
    }

    private String format(List<Vacancy> vacancies) {
        ZonedDateTime now = ZonedDateTime.now(clock).withZoneSameInstant(KYIV);
        boolean morning = now.getHour() < MORNING_ENDS_AT;
        Instant previousDigest = (morning
                ? now.toLocalDate().minusDays(1).atTime(EVENING)
                : now.toLocalDate().atTime(MORNING)).atZone(KYIV).toInstant();
        Instant oldest = morning ? now.toInstant().minus(MAX_AGE) : previousDigest;

        Map<String, Vacancy> unique = new LinkedHashMap<>();
        vacancies.forEach(v -> unique.putIfAbsent(v.link(), v));

        String list = unique.values().stream()
                .filter(v -> v.published().isAfter(oldest))
                .sorted(Comparator.comparing((Vacancy v) -> !v.published().isAfter(previousDigest))
                        .thenComparing(v -> !isPreferredLocation(v))
                        .thenComparing(Vacancy::published, Comparator.reverseOrder()))
                .limit(LIMIT)
                .map(v -> (v.published().isAfter(previousDigest) ? "🆕 " : "• ") + v.title() + "\n" + v.link())
                .collect(Collectors.joining("\n"));

        String header = "💼 " + category + ", без досвіду";
        return list.isEmpty() ? header + ": нових вакансій немає" : header + "\n" + list;
    }

    private static boolean isPreferredLocation(Vacancy vacancy) {
        return vacancy.title().contains("Львів") || vacancy.title().contains("віддалено");
    }

    private List<Vacancy> fetch(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }
        return parse(response.body());
    }

    static List<Vacancy> parse(byte[] rss) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(new ByteArrayInputStream(rss));

        List<Vacancy> vacancies = new ArrayList<>();
        NodeList items = document.getElementsByTagName("item");
        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            vacancies.add(new Vacancy(
                    text(item, "title"),
                    text(item, "link").replaceFirst("\\?.*", ""),
                    ZonedDateTime.parse(text(item, "pubDate"), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()));
        }
        return vacancies;
    }

    private static String text(Element item, String tag) {
        return item.getElementsByTagName(tag).item(0).getTextContent().strip();
    }
}
