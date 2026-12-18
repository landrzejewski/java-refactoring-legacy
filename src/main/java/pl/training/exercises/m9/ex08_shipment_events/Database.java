package pl.training.exercises.m9.ex08_shipment_events;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Baza danych w pamięci: tabele to mapy „klucz wiersza -> wiersz” (wiersze to niezmienne rekordy).
 * Transakcja zapamiętuje stan wszystkich tabel i przywraca go, gdy praca albo zatwierdzenie się nie uda,
 * więc zapisy w jednej transakcji udają się wszystkie albo żaden.
 *
 * <p>Typ wspólny dla wariantów ćwiczenia: tabele są szczegółem modułów, a ta klasa daje tylko mechanikę transakcji
 * i szew dla testów awarii ({@link #failNextCommit}).
 */
public final class Database {
    private final Map<String, Map<String, Object>> tables = new LinkedHashMap<>();
    private final Set<String> failingCommits = new HashSet<>();
    private boolean inTransaction;

    /** Tabela o podanej nazwie, tworzona przy pierwszym użyciu. Kolejność wierszy to kolejność wstawienia. */
    public Map<String, Object> table(String name) {
        return tables.computeIfAbsent(name, key -> new LinkedHashMap<>());
    }

    /**
     * Wykonuje pracę w transakcji o podanej nazwie. Wywołanie wewnątrz innej transakcji dołącza do niej:
     * o zatwierdzeniu decyduje transakcja zewnętrzna.
     */
    public void inTransaction(String name, Runnable work) {
        if (inTransaction) {
            work.run();
            return;
        }
        Map<String, Map<String, Object>> snapshot = snapshot();
        inTransaction = true;
        try {
            work.run();
            if (failingCommits.remove(name)) {
                throw new IllegalStateException("commit failed: " + name);
            }
        } catch (RuntimeException e) {
            restore(snapshot);
            throw e;
        } finally {
            inTransaction = false;
        }
    }

    /** Szew testowy: najbliższe zatwierdzenie transakcji o tej nazwie się nie uda (awaria bazy albo procesu). */
    public void failNextCommit(String transactionName) {
        failingCommits.add(transactionName);
    }

    private Map<String, Map<String, Object>> snapshot() {
        Map<String, Map<String, Object>> copy = new LinkedHashMap<>();
        tables.forEach((name, rows) -> copy.put(name, new LinkedHashMap<>(rows)));
        return copy;
    }

    private void restore(Map<String, Map<String, Object>> snapshot) {
        tables.forEach((name, rows) -> {
            rows.clear();
            rows.putAll(snapshot.getOrDefault(name, Map.of()));
        });
    }
}
