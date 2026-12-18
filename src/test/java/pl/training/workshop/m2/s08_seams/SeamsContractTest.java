package pl.training.workshop.m2.s08_seams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.lang.reflect.Modifier;
import java.time.Clock;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Raport sprzedaży przed i po wprowadzeniu szwów. Każdy wariant ma inny punkt aktywacji (podklasa testowa,
 * konstruktor z dwoma albo trzema parametrami), więc podklasy testów adaptują go w hooku
 * {@link #seamedReport(TestSalesDb, Clock, BiConsumer)}. Warianty nie zależą od testów.
 */
abstract class SeamsContractTest {
    static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    static final Clock FIXED = Clock.fixed(TestSalesDb.REPORT_DAY.atTime(6, 0).atZone(WARSAW).toInstant(), WARSAW);

    private final TestSalesDb db = new TestSalesDb();
    private final List<String> outbox = new ArrayList<>();

    /** Hook wariantu: raport z konstruktora produkcyjnego. */
    protected abstract SalesReport newProductionReport();

    /** Hook wariantu: czy krok ma szwy, przez które test może podać dane, zegar i odebrać raport. */
    protected boolean hasSeams() {
        return false;
    }

    /** Hook wariantu: raport z zależnościami testowymi. Start go nie ma. */
    protected SalesReport seamedReport(TestSalesDb db, Clock clock, BiConsumer<String, String> outbox) {
        throw new UnsupportedOperationException("start nie ma szwów");
    }

    private SalesReport testedReport() {
        assumeTrue(hasSeams(), "start: kodu nie da się uruchomić w teście (brak szwów)");
        return seamedReport(db, FIXED, (to, report) -> outbox.add(to + "\n" + report));
    }

    @Test
    @DisplayName("separacja: instancja produkcyjna nie działa w teście - baza rzuca wyjątek")
    void productionInstanceCannotRunInTest() {
        var error = assertThrows(IllegalStateException.class, () -> newProductionReport().send());
        assertEquals("No connection to production sales database", error.getMessage());
    }

    /** Łapie usunięcie konstruktora bezargumentowego - harmonogram zadań tworzy raport przez refleksję. */
    @Test
    @DisplayName("publiczny konstruktor bezargumentowy istnieje - istniejący klienci bez zmian")
    void publicNoArgConstructorExists() throws NoSuchMethodException {
        var constructor = newProductionReport().getClass().getConstructor();
        assertTrue(Modifier.isPublic(constructor.getModifiers()));
    }

    @Test
    @DisplayName("obserwacja: raport z dnia ze stałego zegara trafia do zarzad@example.com")
    void reportGoesToBoardForFixedDay() {
        testedReport().send();
        assertEquals(List.of("""
                zarzad@example.com
                Sprzedaz: 2 transakcji, razem 479.97 zl
                - A-100: 450.00
                - C-300: 29.97
                """), outbox);
        assertEquals(List.of(TestSalesDb.REPORT_DAY), db.askedDays);
    }

    /** Łapie zamianę fabryki na jedną bazę tworzoną w konstruktorze (zmiana czasu życia połączenia). */
    @Test
    @DisplayName("dwa wywołania send(): baza otwierana dwa razy, jak new w start")
    void databaseOpenedOnEverySend() {
        SalesReport report = testedReport();
        report.send();
        report.send();
        assertEquals(2, db.openings);
        assertEquals(2, outbox.size());
    }
}
