package pl.training.exercises.m3.ex00_delivery_zones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex00. Wspólny dla start (Twój kod) i solution. */
abstract class DeliveryDocumentsContractTest {

    protected abstract DeliveryDocuments delivery();

    protected abstract String variantPackage();

    /** Hook: w ilu plikach zapisano wiedzę o cenie strefy EU (start: 3, cel: 1). */
    protected abstract int filesKnowingEuPrice();

    private static Parcel parcel(Zone zone, String kg) {
        return new Parcel(zone, new BigDecimal(kg));
    }

    @ParameterizedTest(name = "{0} {1} kg kosztuje {2}")
    @CsvSource({
            "LOCAL, 2.5, 9.99",
            "DOMESTIC, 2.5, 14.99",
            "EU, 2.5, 39.99",
            "DOMESTIC, 10.00, 14.99",
            "DOMESTIC, 10.01, 24.99",
            "EU, 12, 49.99"})
    @DisplayName("cennik w podsumowaniu zamówienia")
    void checkoutShipping(Zone zone, String kg, String price) {
        assertEquals(new BigDecimal(price), delivery().checkoutShipping(parcel(zone, kg)));
    }

    @Test
    @DisplayName("etykieta podaje tę samą kwotę co podsumowanie")
    void labelShowsPaidPrice() {
        assertEquals("Z7 | EU | 12 kg | opłacono 49.99", delivery().label("Z7", parcel(Zone.EU, "12")));
    }

    /**
     * Pułapka: granica wagi zapisana w trzech postaciach ({@code > 10}, {@code doubleValue() > 10.0},
     * {@code !(<= 10)}). Właściciel cennika musi zachować „powyżej 10 kg”: {@code >=} da dopłatę dla 10 kg.
     */
    @Test
    @DisplayName("dokładnie 10 kg - bez dopłaty we wszystkich trzech miejscach")
    void tenKilogramsIsNotHeavyAnywhere() {
        Parcel parcel = parcel(Zone.LOCAL, "10.00");
        assertEquals(new BigDecimal("9.99"), delivery().checkoutShipping(parcel));
        assertEquals("Z1 | LOCAL | 10.00 kg | opłacono 9.99", delivery().label("Z1", parcel));
        assertTrue(delivery().courierInvoiceMatches(parcel, new BigDecimal("9.99")));
    }

    @Test
    @DisplayName("kontrola faktury kuriera wykrywa zawyżoną kwotę i akceptuje zapis 39.990")
    void courierInvoiceCheck() {
        Parcel parcel = parcel(Zone.EU, "1");
        assertTrue(delivery().courierInvoiceMatches(parcel, new BigDecimal("39.990")));
        assertFalse(delivery().courierInvoiceMatches(parcel, new BigDecimal("49.99")));
    }

    @Nested
    @DisplayName("koszt zmiany ceny strefy EU (miary)")
    class CostOfChange {
        /**
         * Szukamy ceny (39.99 albo 3999 w groszach), a nie słowa EU: w start strefa EU kryje się w
         * {@code else} i {@code default}, więc wyszukiwanie nazwy strefy znalazłoby jedną kopię z trzech.
         */
        @Test
        @DisplayName("liczba plików, które znają cenę EU")
        void filesToEdit() {
            Pattern eu = Pattern.compile("39\\.?99");
            long files = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                    .filter(text -> eu.matcher(text).find()).count();
            assertEquals(filesKnowingEuPrice(), files);
        }

        /** Pułapka ze slajdu: zasada bez przyczyny dodaje koszt. Cennik trzech stałych cen nie potrzebuje refleksji. */
        @Test
        @DisplayName("bez silnika reguł: żadnego ładowania klas po nazwie")
        void noReflection() {
            assertFalse(Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                    .anyMatch(text -> text.contains("Class.forName") || text.contains("newInstance")));
        }
    }
}
