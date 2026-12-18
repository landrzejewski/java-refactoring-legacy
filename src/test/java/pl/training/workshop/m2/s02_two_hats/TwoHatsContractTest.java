package pl.training.workshop.m2.s02_two_hats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Koszty dostawy przed dodaniem paczkomatu. Testy w {@code @Nested} istniejących przewoźników NIE zmieniają
 * się w żadnym kroku: w kapeluszu refaktoryzacji to one potwierdzają, że zachowanie zostało (slajd 2.2).
 *
 * <p>Nowa funkcja ma osobny test {@link #parcelLocker()} sterowany hookiem {@link #supportsParcelLocker()}:
 * start i step1 nadal odrzucają PARCEL_LOCKER, od step2 jest nowa reguła. To już nie refaktoryzacja -
 * osobny commit i osobny test.
 */
abstract class TwoHatsContractTest {

    /** Hook wariantu: kalkulator danego kroku. */
    protected abstract Shipping newCalculator();

    /** Hook wariantu: czy krok ma już funkcję PARCEL_LOCKER (kapelusz funkcji, krok 2). */
    protected boolean supportsParcelLocker() {
        return false;
    }

    private BigDecimal cost(String carrier, String orderValue, double weightKg) {
        return newCalculator().cost(carrier, new BigDecimal(orderValue), weightKg);
    }

    @Nested
    @DisplayName("kurier")
    class Courier {
        @Test
        @DisplayName("do 5 kg: 14.99")
        void baseUpToFiveKg() {
            assertEquals(new BigDecimal("14.99"), cost("COURIER", "100.00", 5.0));
        }

        @Test
        @DisplayName("8 kg: 14.99 + 3 x 2.00 = 20.99")
        void surchargePerKgAboveFive() {
            assertEquals(new BigDecimal("20.99"), cost("COURIER", "100.00", 8.0));
        }

        @Test
        @DisplayName("darmowy od 300.00 włącznie, 299.99 płatny")
        void freeFrom300Inclusive() {
            assertEquals(new BigDecimal("0.00"), cost("COURIER", "300.00", 2.0));
            assertEquals(new BigDecimal("14.99"), cost("COURIER", "299.99", 2.0));
        }

        /**
         * Błąd znaleziony podczas refaktoryzacji w kroku 1: regulamin mówi „2.00 za każdy rozpoczęty kilogram
         * powyżej 5”, a kod obcina wagę ({@code (int) weightKg}). Test utrwala obecne zachowanie (16.99, a nie
         * 18.99). Poprawka to zmiana zachowania: decyzja właściciela cennika, osobny commit, zmiana tego testu.
         */
        @Test
        @DisplayName("ZNANY BŁĄD: 6.7 kg liczone jak 6 kg (16.99 zamiast 18.99) - zgłoszony, nie naprawiany")
        void knownBug_weightTruncated() {
            assertEquals(new BigDecimal("16.99"), cost("COURIER", "100.00", 6.7));
        }
    }

    @Nested
    @DisplayName("ekspres")
    class Express {
        @Test
        @DisplayName("do 10 kg włącznie: 29.99, bez darmowej dostawy nawet dla dużych zamówień")
        void baseUpToTenKg() {
            assertEquals(new BigDecimal("29.99"), cost("EXPRESS", "1000.00", 10.0));
        }

        @Test
        @DisplayName("powyżej 10 kg: +10.00")
        void heavySurcharge() {
            assertEquals(new BigDecimal("39.99"), cost("EXPRESS", "100.00", 10.5));
        }
    }

    @Nested
    @DisplayName("punkt odbioru")
    class PickupPoint {
        @Test
        @DisplayName("9.99, darmowy od 150.00 włącznie")
        void freeFrom150Inclusive() {
            assertEquals(new BigDecimal("9.99"), cost("PICKUP_POINT", "149.99", 1.0));
            assertEquals(new BigDecimal("0.00"), cost("PICKUP_POINT", "150.00", 1.0));
        }
    }

    @Test
    @DisplayName("nieznany przewoźnik: IllegalArgumentException 'Unknown carrier: POST'")
    void unknownCarrier() {
        var error = assertThrows(IllegalArgumentException.class, () -> cost("POST", "100.00", 1.0));
        assertEquals("Unknown carrier: POST", error.getMessage());
    }

    @Test
    @DisplayName("PARCEL_LOCKER: przed krokiem 2 nieznany, od kroku 2 8.99 i darmowy POWYŻEJ 200.00")
    void parcelLocker() {
        if (supportsParcelLocker()) {
            assertEquals(new BigDecimal("8.99"), cost("PARCEL_LOCKER", "200.00", 1.0));
            assertEquals(new BigDecimal("0.00"), cost("PARCEL_LOCKER", "200.01", 1.0));
        } else {
            var error = assertThrows(IllegalArgumentException.class, () -> cost("PARCEL_LOCKER", "200.01", 1.0));
            assertEquals("Unknown carrier: PARCEL_LOCKER", error.getMessage());
        }
    }

    @Nested
    @DisplayName("konfiguracja carriers.properties")
    class Configuration {
        /**
         * Łapie Rename klasy linku (np. CourierTracking -> CourierTrackingLinks) poleceniem IDE: kod się
         * kompiluje, wszystkie odwołania w Javie są poprawione, a napis w konfiguracji wskazuje klasę, której
         * już nie ma. Bez tego testu błąd wyszedłby dopiero na produkcji, przy pierwszym śledzeniu paczki.
         */
        @Test
        @DisplayName("każda klasa wskazana w konfiguracji istnieje w pakiecie kalkulatora i implementuje TrackingLinks")
        void everyConfiguredClassLoads() throws ClassNotFoundException {
            String packageName = newCalculator().getClass().getPackageName();
            for (String carrier : CarrierConfiguration.load().stringPropertyNames()) {
                String className = packageName + "." + CarrierConfiguration.load().getProperty(carrier);
                assertTrue(TrackingLinks.class.isAssignableFrom(Class.forName(className)), className);
            }
        }

        @Test
        @DisplayName("linki śledzenia dla wszystkich skonfigurowanych przewoźników")
        void trackingUrls() {
            Shipping calculator = newCalculator();
            assertEquals("https://kurier.example/track?n=P1", calculator.trackingUrl("COURIER", "P1"));
            assertEquals("https://express.example/p/P2", calculator.trackingUrl("EXPRESS", "P2"));
            assertEquals("https://punkty.example/paczka/P3", calculator.trackingUrl("PICKUP_POINT", "P3"));
        }
    }

    @Test
    @DisplayName("nieznany przewoźnik w śledzeniu: ten sam wyjątek co w koszcie")
    void unknownCarrierTracking() {
        var error = assertThrows(IllegalArgumentException.class, () -> newCalculator().trackingUrl("POST", "P1"));
        assertEquals("Unknown carrier: POST", error.getMessage());
    }
}
