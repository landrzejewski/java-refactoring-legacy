package pl.training.support;

import java.util.ArrayList;
import java.util.List;

/**
 * Wspólny rejestrator efektów ubocznych. Dublery testowe (bramka płatności, poczta, repozytorium)
 * zapisują tu, co zrobiły, a test porównuje całą listę - razem z kolejnością.
 *
 * <pre>{@code
 * var log = new EventLog();
 * PaymentGateway gateway = (order, amount) -> log.record("charge " + order + " " + amount);
 * Mailer mailer = (to, text) -> log.record("mail " + to);
 * ...
 * assertEquals(List.of("charge O1 123.00", "mail jan@example.com"), log.events());
 * }</pre>
 */
public final class EventLog {
    private final List<String> events = new ArrayList<>();

    public void record(String event) {
        events.add(event);
    }

    /** Kopia zapisanych zdarzeń w kolejności wystąpienia. */
    public List<String> events() {
        return List.copyOf(events);
    }

    /** Zdarzenia zaczynające się od podanego prefiksu, np. {@code "mail"}. */
    public List<String> eventsStartingWith(String prefix) {
        return events.stream().filter(event -> event.startsWith(prefix)).toList();
    }

    public int count(String prefix) {
        return eventsStartingWith(prefix).size();
    }

    public void clear() {
        events.clear();
    }

    @Override
    public String toString() {
        return events.toString();
    }
}
