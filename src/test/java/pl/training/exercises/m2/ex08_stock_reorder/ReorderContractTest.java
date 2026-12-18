package pl.training.exercises.m2.ex08_stock_reorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Nocne uzupełnianie stanów przed i po wprowadzeniu szwów. Testy obserwacji są pomijane dla start (brak
 * szwów) - po Twojej refaktoryzacji nadpisz w {@code StartTest} hooki {@code hasSeams()} i {@code seamedJob(...)}.
 */
abstract class ReorderContractTest {
    static final Instant NIGHT = Instant.parse("2026-03-02T01:00:00Z");
    static final List<StockLevel> LEVELS = List.of(
            new StockLevel("A-100", 2, 5, 20),
            new StockLevel("B-200", 5, 5, 10),
            new StockLevel("C-300", 0, 10, 50));

    protected int openings;
    private final List<String> sent = new ArrayList<>();

    protected abstract ReorderJob newProductionJob();

    protected boolean hasSeams() {
        return false;
    }

    /** Hook: zadanie z fabryką stanów (każde wywołanie to „nowe połączenie”), stałym zegarem i odbiorcą EDI. */
    protected ReorderJob seamedJob(Supplier<List<StockLevel>> db, Clock clock, BiConsumer<String, String> edi) {
        throw new UnsupportedOperationException("start nie ma szwów");
    }

    private ReorderJob testedJob() {
        assumeTrue(hasSeams(), "start: kodu nie da się uruchomić w teście");
        Supplier<List<StockLevel>> db = () -> {
            openings++;
            return LEVELS;
        };
        return seamedJob(db, Clock.fixed(NIGHT, ZoneOffset.UTC), (channel, message) -> sent.add(channel + " " + message));
    }

    @Test
    @DisplayName("separacja: instancja produkcyjna nie działa w teście - baza magazynu rzuca wyjątek")
    void productionJobCannotRunInTest() {
        var error = assertThrows(IllegalStateException.class, () -> newProductionJob().run());
        assertEquals("No connection to warehouse database", error.getMessage());
    }

    @Test
    @DisplayName("publiczny konstruktor bezargumentowy istnieje (harmonogram zadań używa refleksji)")
    void publicNoArgConstructorExists() throws NoSuchMethodException {
        newProductionJob().getClass().getConstructor();
    }

    @Test
    @DisplayName("obserwacja: komunikaty EDI tylko dla towarów PONIŻEJ minimum, ze znacznikiem czasu z zegara")
    void reordersBelowMinimumOnly() {
        testedJob().run();
        assertEquals(List.of(
                "ORDERS REORDER;A-100;20;2026-03-02T01:00:00Z",
                "ORDERS REORDER;C-300;50;2026-03-02T01:00:00Z"), sent);
    }

    @Test
    @DisplayName("dwa przebiegi: baza otwierana przy każdym run(), jak new w start")
    void databaseOpenedOnEveryRun() {
        ReorderJob job = testedJob();
        job.run();
        job.run();
        assertEquals(2, openings);
    }
}
