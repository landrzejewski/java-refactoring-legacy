package pl.training.exercises.m8.ex02_quotes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Cennik przesyłek z punktu widzenia klienta. Te same testy uruchamia {@link QuotesTest} na kodzie startowym
 * (sam stary system) i na rozwiązaniu (fasada, która część typów kieruje do nowej wyceny): odpowiedzi mają być takie same.
 * Testy korzystają tylko z kontraktu: {@link QuoteService} i {@link Shipment}.
 */
abstract class QuotesContract {

    protected abstract QuoteService quotes();

    private BigDecimal quote(String type, int grams, int length, int width, int height, String declared) {
        return quotes().quote(new Shipment(type, grams, length, width, height,
                declared == null ? null : new BigDecimal(declared)));
    }

    private BigDecimal parcel(int grams) {
        return quote("PARCEL", grams, 40, 30, 20, null);
    }

    private BigDecimal pallet(int grams) {
        return quote("PALLET", grams, 120, 80, 150, null);
    }

    @ParameterizedTest(name = "list {0} g -> {1}")
    @CsvSource({
            "1,    5.50",
            "500,  5.50",
            "501,  8.00",
            "1000, 8.00"})
    void letterPriceDependsOnWeight(int grams, String expected) {
        assertEquals(new BigDecimal(expected), quote("LETTER", grams, 30, 20, 1, null));
    }

    @Test
    void letterIsNeverInsured() {
        assertEquals(new BigDecimal("5.50"), quote("LETTER", 100, 30, 20, 1, "5000"));
    }

    @Test
    void letterAboveOneKilogramIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> quote("LETTER", 1001, 30, 20, 1, null));
        assertEquals("List moze wazyc najwyzej 1000 g", error.getMessage());
    }

    @ParameterizedTest(name = "paczka {0} g -> {1}")
    @CsvSource({
            "1,     14.00",
            "5000,  14.00",
            "5001,  15.20",
            "6000,  15.20",
            "6001,  16.40",
            "30000, 44.00"})
    void parcelPaysForEveryStartedKilogramAboveFive(int grams, String expected) {
        assertEquals(new BigDecimal(expected), parcel(grams));
    }

    @Test
    void parcelAboveThirtyKilogramsIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> parcel(30001));
        assertEquals("Paczka moze wazyc najwyzej 30 kg", error.getMessage());
    }

    @ParameterizedTest(name = "paczka {0}x{1}x{2} cm -> {3}")
    @CsvSource({
            "100, 40, 30, 14.00",
            "101, 40, 30, 39.00",
            "40, 101, 30, 39.00",
            "40, 30, 101, 39.00",
            "80, 60, 60,  14.00",
            "80, 61, 60,  39.00"})
    void oversizeParcelPaysSurcharge(int length, int width, int height, String expected) {
        assertEquals(new BigDecimal(expected), quote("PARCEL", 2000, length, width, height, null));
    }

    @ParameterizedTest(name = "paczka o wartosci {0} -> {1}")
    @CsvSource({
            "500.00,  14.00",
            "500.01,  19.00",
            "1234.50, 26.35",
            "2000,    34.00"})
    void parcelInsuranceIsOnePercentAboveFiveHundred(String declared, String expected) {
        assertEquals(new BigDecimal(expected), quote("PARCEL", 2000, 40, 30, 20, declared));
    }

    @Test
    void parcelRulesAddUp() {
        assertEquals(new BigDecimal("62.60"), quote("PARCEL", 7200, 120, 40, 30, "2000"));
    }

    @ParameterizedTest(name = "paleta {0} g -> {1}")
    @CsvSource({
            "1,       120.00",
            "300000,  120.00",
            "300001,  120.35",
            "450000,  172.50",
            "1000000, 365.00"})
    void palletPaysForEveryStartedKilogramAboveThreeHundred(int grams, String expected) {
        assertEquals(new BigDecimal(expected), pallet(grams));
    }

    @Test
    void palletAboveOneTonIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> pallet(1000001));
        assertEquals("Paleta moze wazyc najwyzej 1000 kg", error.getMessage());
    }

    @ParameterizedTest(name = "paleta o wartosci {0} -> {1}")
    @CsvSource({
            "500,   120.00",
            "501,   122.51",
            "10000, 170.00"})
    void palletInsuranceIsHalfPercentAboveFiveHundred(String declared, String expected) {
        assertEquals(new BigDecimal(expected), quote("PALLET", 200000, 120, 80, 150, declared));
    }

    @Test
    void palletHasNoOversizeSurcharge() {
        assertEquals(new BigDecimal("120.00"), quote("PALLET", 200000, 240, 120, 220, null));
    }

    @Test
    void unknownTypeIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> quote("ENVELOPE", 100, 30, 20, 1, null));
        assertEquals("Nieznany typ przesylki: ENVELOPE", error.getMessage());
    }
}
