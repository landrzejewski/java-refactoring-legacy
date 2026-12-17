package pl.training.exercises.m6.ex01_shipping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie wyceny wysyłek. Te same testy uruchamia {@link ShippingTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link ShippingDesk}, {@link Parcel} i {@link Quote}.
 */
abstract class ShippingContract {

    protected abstract ShippingDesk desk();

    @ParameterizedTest(name = "{0}, {1} g -> {2} zl")
    @CsvSource({
            "AUTOMAT,     1, 12.99",
            "AUTOMAT,  8000, 12.99",
            "AUTOMAT,  8001, 13.99",
            "AUTOMAT, 16000, 13.99",
            "AUTOMAT, 16001, 15.49",
            "AUTOMAT, 25000, 15.49",
            "KURIER,    500, 14.00",
            "KURIER,   1000, 14.00",
            "KURIER,   1001, 15.20",
            "KURIER,   2000, 15.20",
            "KURIER,   2001, 16.40",
            "KURIER,  31500, 51.20",
            "EKSPRES,  1000, 24.00",
            "EKSPRES,  1001, 24.90",
            "EKSPRES,  5000, 27.60",
            "EKSPRES, 40000, 59.10",
            "POCZTA,   1000, 10.50",
            "POCZTA,   1001, 13.50",
            "POCZTA,   2000, 13.50",
            "POCZTA,   2001, 17.00",
            "POCZTA,   5000, 17.00",
            "POCZTA,   5001, 24.00",
            "POCZTA,  20000, 24.00"})
    void priceDependsOnCarrierAndWeight(String carrier, int grams, String expectedPrice) {
        Quote quote = desk().quote(new Parcel(carrier, grams, false));

        assertEquals(carrier, quote.carrier());
        assertPrice(expectedPrice, quote.price());
    }

    @ParameterizedTest(name = "{0} za pobraniem -> {1} zl")
    @CsvSource({
            "AUTOMAT, 16.49",
            "KURIER,  19.00",
            "EKSPRES, 30.00",
            "POCZTA,  14.50"})
    void cashOnDeliveryFeeDependsOnCarrier(String carrier, String expectedPrice) {
        assertPrice(expectedPrice, desk().quote(new Parcel(carrier, 1000, true)).price());
    }

    @Test
    void cashOnDeliveryFeeIsAddedToHeavierParcelsToo() {
        assertPrice("20.20", desk().quote(new Parcel("KURIER", 1500, true)).price());
        assertPrice("18.99", desk().quote(new Parcel("AUTOMAT", 20000, true)).price());
    }

    @ParameterizedTest(name = "{0} -> {1} dni")
    @CsvSource({
            "AUTOMAT, 2",
            "KURIER,  2",
            "EKSPRES, 1",
            "POCZTA,  3"})
    void deliveryDaysDependOnCarrier(String carrier, int expectedDays) {
        assertEquals(expectedDays, desk().quote(new Parcel(carrier, 1000, false)).deliveryDays());
    }

    @ParameterizedTest(name = "{0}: limit {1} g")
    @CsvSource({
            "AUTOMAT, 25000",
            "KURIER,  31500",
            "EKSPRES, 40000",
            "POCZTA,  20000"})
    void parcelAboveCarrierLimitIsRejected(String carrier, int limit) {
        desk().quote(new Parcel(carrier, limit, false));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk().quote(new Parcel(carrier, limit + 1, false)));
        assertEquals("Paczka za ciezka dla " + carrier + ": " + (limit + 1) + " g (limit " + limit + " g)",
                error.getMessage());
    }

    @ParameterizedTest(name = "waga {0} g")
    @CsvSource({"0", "-250"})
    void weightMustBePositive(int grams) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk().quote(new Parcel("KURIER", grams, false)));
        assertEquals("Nieprawidlowa waga: " + grams + " g", error.getMessage());
    }

    @ParameterizedTest(name = "kod \"{0}\"")
    @CsvSource({"UFO", "kurier", "Poczta"})
    void unknownCarrierIsRejected(String code) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk().quote(new Parcel(code, 1000, false)));
        assertEquals("Nieznany przewoznik: " + code, error.getMessage());
    }

    @Test
    void unknownCarrierIsReportedBeforeInvalidWeight() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk().quote(new Parcel("UFO", 0, false)));
        assertEquals("Nieznany przewoznik: UFO", error.getMessage());
    }

    @Test
    void offersAreSortedByPrice() {
        List<Quote> offers = desk().offers(5000, false);

        assertEquals(List.of("AUTOMAT", "POCZTA", "KURIER", "EKSPRES"), carriers(offers));
        assertPrice("12.99", offers.get(0).price());
        assertPrice("17.00", offers.get(1).price());
        assertPrice("18.80", offers.get(2).price());
        assertPrice("27.60", offers.get(3).price());
        assertEquals(List.of(2, 3, 2, 1), offers.stream().map(Quote::deliveryDays).toList());
    }

    @Test
    void cashOnDeliveryChangesOrderOfOffers() {
        List<Quote> offers = desk().offers(1000, true);

        assertEquals(List.of("POCZTA", "AUTOMAT", "KURIER", "EKSPRES"), carriers(offers));
        assertPrice("14.50", offers.get(0).price());
        assertPrice("16.49", offers.get(1).price());
    }

    @ParameterizedTest(name = "{0} g -> {1}")
    @CsvSource(delimiter = ';', value = {
            "20000; AUTOMAT POCZTA KURIER EKSPRES",
            "20001; AUTOMAT KURIER EKSPRES",
            "25001; KURIER EKSPRES",
            "31501; EKSPRES",
            "40001; ''",
            "0;     ''"})
    void offersSkipCarriersThatCannotTakeTheParcel(int grams, String expectedCarriers) {
        List<String> expected = expectedCarriers.isBlank() ? List.of() : List.of(expectedCarriers.split(" "));

        assertEquals(expected, carriers(desk().offers(grams, false)));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = ';', value = {
            "AUTOMAT; 2500;  false; Automat paczkowy | 2.500 kg | AU-123456",
            "KURIER;  31500; false; Kurier standard | 31.500 kg | KS-123456",
            "EKSPRES; 7;     false; Kurier ekspres | 0.007 kg | KE-123456",
            "POCZTA;  750;   true;  Poczta | 0.750 kg | PP-123456 | POBRANIE"})
    void labelShowsCarrierWeightAndTrackingNumber(String carrier, int grams, boolean cod, String expected) {
        assertEquals(expected, desk().label(new Parcel(carrier, grams, cod), "123456"));
    }

    @Test
    void labelForUnknownCarrierIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk().label(new Parcel("UFO", 1000, false), "1"));
        assertEquals("Nieznany przewoznik: UFO", error.getMessage());
    }

    @Test
    void offersReturnQuotesEqualToSingleQuotes() {
        List<Quote> offers = desk().offers(12000, true);

        assertEquals(4, offers.size());
        for (Quote offer : offers) {
            Quote single = desk().quote(new Parcel(offer.carrier(), 12000, true));
            assertPrice(single.price().toPlainString(), offer.price());
            assertEquals(single.deliveryDays(), offer.deliveryDays());
        }
    }

    private static List<String> carriers(List<Quote> offers) {
        return offers.stream().map(Quote::carrier).toList();
    }

    private static void assertPrice(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "oczekiwano " + expected + " zl, jest " + actual);
    }
}
