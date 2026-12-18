package pl.training.workshop.m2.s07_characterization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static pl.training.workshop.m2.s07_characterization.Item.item;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;

/**
 * Testy charakteryzujące: opisują, co kod ROBI, także gdy wygląda to na błąd (slajd 2.7). Każda oczekiwana
 * wartość pochodzi z obserwacji programu procedurą „zła asercja -> odczyt z komunikatu -> wklejenie”.
 *
 * <p>Wynik wzorcowy raportu ({@code m2-s07-daily-report.txt}) jest jeden dla wszystkich wariantów: maska
 * daty działa także wtedy, gdy kod ma już szew zegara.
 */
abstract class CharacterizationContractTest {
    static final List<OrderRecord> ORDERS = List.of(
            new OrderRecord("ZAM-1", "jan@example.com", List.of(item("A-100", 11))),
            new OrderRecord("ZAM-2", "ewa@example.com", List.of(item("B-200", 1), item("C-300", 3))),
            new OrderRecord("ZAM-3", "jan@example.com", List.of(item("C-300", 11))),
            new OrderRecord("ZAM-4", "adam@example.com", List.of(item("A-100", 10))));
    static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    static final LocalDateTime REPORT_TIME = LocalDateTime.of(2026, 3, 2, 8, 0);

    private Locale originalLocale;

    /** Hook wariantu: cennik, którego używa raport w danym kroku (start, step1: LegacyPricing; step2: Pricing). */
    protected abstract PriceCalculation newPricing();

    /** Hook wariantu: raport przez stary konstruktor - istnieje w każdym kroku. */
    protected abstract DailyReport newReport(List<OrderRecord> orders);

    /** Hook wariantu: czy krok ma szwy zegara i ustawień regionalnych (od kroku 1). */
    protected boolean hasClockAndLocaleSeams() {
        return false;
    }

    /** Hook wariantu: raport przez szew. Nadpisują go kroki, które mają szew. */
    protected DailyReport newReport(List<OrderRecord> orders, Clock clock, Locale locale) {
        throw new UnsupportedOperationException("ten krok nie ma szwu zegara i ustawień regionalnych");
    }

    @BeforeEach
    void fixLocale() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    private BigDecimal total(Item... items) {
        return newPricing().total(items);
    }

    @Nested
    @DisplayName("cennik: klasy równoważności i granice")
    class PricingCharacterization {
        /** Krok 2 procedury: assertEquals(new BigDecimal("0"), ...) -> „expected: <0> but was: <450.00>”. */
        @Test
        @DisplayName("przykład ze slajdu: item(\"A-100\", 10) -> 450.00 (wartość odczytana z komunikatu złej asercji)")
        void slideExample() {
            assertEquals(new BigDecimal("450.00"), total(item("A-100", 10)));
        }

        /**
         * Rozbieżność z regulaminem utrwalona w nazwie testu. Poprawka (rabat od 10) to zmiana zachowania:
         * decyzja właściciela reguły, osobny commit i zmiana tego testu.
         */
        @Test
        @DisplayName("ROZBIEŻNOŚĆ: rabat hurtowy od 11 sztuk (regulamin: od 10) - 10 szt. 450.00, 11 szt. 470.25")
        void bulkDiscountFrom11_regulationSays10() {
            assertEquals(new BigDecimal("450.00"), total(item("A-100", 10)));
            assertEquals(new BigDecimal("470.25"), total(item("A-100", 11)));
        }

        @Test
        @DisplayName("rabat liczony na pozycję: 6 + 6 sztuk to 12 sztuk, ale bez rabatu (990.00)")
        void discountPerLineNotPerOrder() {
            assertEquals(new BigDecimal("990.00"), total(item("A-100", 6), item("B-200", 6)));
        }

        @Test
        @DisplayName("zaokrąglenie pozycji z rabatem: 11 x 9.99 = 109.89 -> 104.40")
        void discountRounding() {
            assertEquals(new BigDecimal("104.40"), total(item("C-300", 11)));
        }

        @Test
        @DisplayName("pusta lista: 0 bez miejsc po przecinku")
        void emptyGivesUnscaledZero() {
            assertEquals(new BigDecimal("0"), total());
        }

        @Test
        @DisplayName("zero sztuk: 0.00")
        void zeroQuantity() {
            assertEquals(new BigDecimal("0.00"), total(item("A-100", 0)));
        }

        @Test
        @DisplayName("ujemna ilość: kwota ujemna, bez walidacji (-90.00)")
        void negativeQuantityIsNotValidated() {
            assertEquals(new BigDecimal("-90.00"), total(item("A-100", -2)));
        }

        @Test
        @DisplayName("null zamiast listy pozycji albo pozycji: NullPointerException")
        void nullInputs() {
            assertThrows(NullPointerException.class, () -> newPricing().total((Item[]) null));
            assertThrows(NullPointerException.class, () -> newPricing().total(item("A-100", 1), null));
        }

        @Test
        @DisplayName("nieznany indeks: IllegalArgumentException 'unknown sku Z-999'")
        void unknownSku() {
            var error = assertThrows(IllegalArgumentException.class, () -> total(item("Z-999", 1)));
            assertEquals("unknown sku Z-999", error.getMessage());
        }
    }

    @Nested
    @DisplayName("raport dzienny")
    class Report {
        @Test
        @DisplayName("wynik wzorcowy z maską daty i ustalonym Locale.GERMANY - ten sam plik dla każdego kroku")
        void goldenMasterWithMaskedDate() {
            Approvals.verify("m2-s07-daily-report.txt", ReportMask.mask(newReport(ORDERS).render()));
        }

        @Test
        @DisplayName("od kroku 1: data z ustalonego zegara, bez maski")
        void dateFromFixedClock() {
            assumeTrue(hasClockAndLocaleSeams(), "start nie ma szwu zegara - data tylko maskowana");
            Clock clock = Clock.fixed(REPORT_TIME.atZone(WARSAW).toInstant(), WARSAW);
            String report = newReport(ORDERS, clock, Locale.GERMANY).render();
            String expected = ReportMask.mask(report).replace("Data: <data>", "Data: 2026-03-02T08:00");
            assertEquals(expected, ReportMask.sortCustomerLines(report));
        }

        @Test
        @DisplayName("od kroku 1: jawne Locale.US wygrywa z domyślnym Locale.GERMANY")
        void explicitLocaleWins() {
            assumeTrue(hasClockAndLocaleSeams(), "start nie ma szwu ustawień regionalnych");
            String report = newReport(ORDERS, Clock.systemUTC(), Locale.US).render();
            assertEquals("Suma: 1174.62", report.lines().filter(l -> l.startsWith("Suma")).findFirst().orElseThrow());
        }

        @Test
        @DisplayName("stary konstruktor nadal czyta domyślne ustawienia regionalne przy każdym render()")
        void oldConstructorReadsDefaultLocaleOnRender() {
            DailyReport report = newReport(ORDERS);
            Locale.setDefault(Locale.US);
            assertEquals("Suma: 1174.62", report.render().lines().filter(l -> l.startsWith("Suma")).findFirst().orElseThrow());
        }
    }
}
