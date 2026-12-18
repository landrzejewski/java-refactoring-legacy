package pl.training.exercises.m6.ex11_scanner_commands;

import java.util.HashMap;
import java.util.Map;

import pl.training.support.EventLog;

/** Magazyn w pamięci zapisujący zmiany w {@link EventLog}. */
final class InMemoryStock implements Stock {
    final EventLog log = new EventLog();
    private final Map<String, Integer> quantities = new HashMap<>();

    void given(String sku, String location, int quantity) {
        quantities.put(sku + "@" + location, quantity);
    }

    @Override
    public int quantity(String sku, String location) {
        return quantities.getOrDefault(sku + "@" + location, 0);
    }

    @Override
    public void add(String sku, String location, int quantity) {
        quantities.merge(sku + "@" + location, quantity, Integer::sum);
        log.record("add " + sku + "@" + location + " " + quantity);
    }

    @Override
    public void remove(String sku, String location, int quantity) {
        quantities.merge(sku + "@" + location, -quantity, Integer::sum);
        log.record("remove " + sku + "@" + location + " " + quantity);
    }

    @Override
    public void adjust(String sku, String location, int delta, String reason) {
        quantities.merge(sku + "@" + location, delta, Integer::sum);
        log.record("adjust " + sku + "@" + location + " " + delta + " " + reason);
    }
}
