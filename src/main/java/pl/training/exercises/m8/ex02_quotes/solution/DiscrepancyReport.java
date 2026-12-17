package pl.training.exercises.m8.ex02_quotes.solution;

import java.util.ArrayList;
import java.util.List;

/** Rozbieżności znalezione przez weryfikację w cieniu. W produkcji byłby to log albo metryka z alertem. */
public final class DiscrepancyReport {

    private final List<String> entries = new ArrayList<>();

    void record(String entry) {
        entries.add(entry);
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
