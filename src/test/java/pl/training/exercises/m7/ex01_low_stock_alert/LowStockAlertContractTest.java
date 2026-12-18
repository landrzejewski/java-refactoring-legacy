package pl.training.exercises.m7.ex01_low_stock_alert;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Kontrakt zadania alertów magazynowych. Wspólny dla start (Twój kod) i solution.
 *
 * <p>Dopóki start nie ma szwów, {@code StartTest.newJob} zwraca {@code null}, a testy zachowania są pomijane
 * (dylemat Feathersa). Gdy dodasz konstruktor ze szwami, zmień ten hook w {@code StartTest} tak, żeby z niego
 * korzystał - od tej chwili testy zachowania pilnują Twoich dalszych kroków.
 */
abstract class LowStockAlertContractTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-14T09:15:00Z"), ZoneOffset.UTC);

    private final EventLog log = new EventLog();
    private int warehouseReads;

    /** Hook: zadanie z konstruktora produkcyjnego (bez parametrów). */
    protected abstract Runnable productionJob();

    /** Hook: zadanie z podstawionymi zależnościami albo {@code null}, gdy wariant nie ma jeszcze szwów. */
    protected abstract Runnable newJob(Supplier<WarehouseDb> warehouse, Clock clock, BiConsumer<String, String> sms);

    /** Dla rozwiązania: wyodrębniony interfejs ma tylko metodę, której używa zadanie. */
    protected static void assertSingleMethodInterface(Class<?> type) {
        assertTrue(type.isInterface());
        assertEquals(List.of("send"), Arrays.stream(type.getDeclaredMethods()).map(Method::getName).toList());
    }

    private Runnable job(StockLevel... levels) {
        Runnable job = newJob(() -> {
            warehouseReads++;
            return new WarehouseDb(List.of(levels));
        }, CLOCK, (phone, text) -> log.record(phone + " | " + text));
        assumeTrue(job != null, "start nie ma szwu – dylemat Feathersa; po dodaniu konstruktora zmień hook w StartTest");
        return job;
    }

    /**
     * Łapie: zachłanne pobranie zależności w konstruktorze bez parametrów, np. {@code SmsGateway.getInstance()::send}
     * albo {@code new WarehouseDb()} w polu. Start niczego nie otwierał przy tworzeniu zadania.
     */
    @Test
    @DisplayName("utworzenie zadania produkcyjnego niczego nie otwiera")
    void productionConstructorDoesNotConnect() {
        assertDoesNotThrow(this::productionJob);
    }

    @Test
    @DisplayName("zadanie produkcyjne bez sieci produkcyjnej pada dopiero w run()")
    void productionRunNeedsWarehouse() {
        Runnable job = productionJob();
        var error = assertThrows(IllegalStateException.class, job::run);
        assertTrue(error.getMessage().startsWith("cannot connect to warehouse database"), error.getMessage());
    }

    /** Łapie: przesunięcie granicy ({@code <=} zamiast {@code <}). Stan równy progowi to jeszcze nie alarm. */
    @Test
    @DisplayName("SMS tylko dla produktów PONIŻEJ progu - stan równy progowi bez alarmu")
    void alertsOnlyBelowThreshold() {
        job(new StockLevel("MUG-1", 2, 3), new StockLevel("BOOK-1", 5, 5), new StockLevel("CABLE-1", 40, 10)).run();
        assertEquals(List.of("+48600100200 | Niski stan MUG-1: zostało 2 szt. (próg 3), 2026-03-14T09:15:00Z"),
                log.events());
    }

    /** Łapie: pozostawienie {@code Instant.now()} - znacznik czasu musi pochodzić z podanego zegara. */
    @Test
    @DisplayName("znacznik czasu w SMS pochodzi z podanego zegara")
    void timestampComesFromTheClock() {
        job(new StockLevel("PHONE-1", 0, 2)).run();
        assertEquals(List.of("+48600100200 | Niski stan PHONE-1: zostało 0 szt. (próg 2), 2026-03-14T09:15:00Z"),
                log.events());
    }

    /** Łapie: przekazanie gotowej bazy zamiast fabryki - start czytał magazyn przy każdym przebiegu. */
    @Test
    @DisplayName("każdy przebieg czyta magazyn od nowa")
    void readsWarehouseOnEveryRun() {
        Runnable job = job(new StockLevel("MUG-1", 2, 3));
        job.run();
        job.run();
        assertEquals(2, warehouseReads);
        assertEquals(2, log.events().size());
    }
}
