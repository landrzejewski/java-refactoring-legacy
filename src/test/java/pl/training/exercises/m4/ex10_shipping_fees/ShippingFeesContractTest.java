package pl.training.exercises.m4.ex10_shipping_fees;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Opłata za dostawę, wspólna dla start (Twój kod) i solution. Kurier liczy 12.50 netto za paczkę. */
abstract class ShippingFeesContractTest {
    private int calls;
    private int failuresLeft;

    private final CourierApi courier = weightKg -> {
        calls++;
        if (failuresLeft > 0) {
            failuresLeft--;
            throw new IllegalStateException("kurier niedostępny");
        }
        return new BigDecimal("12.50");
    };

    protected abstract FeeCalculator newFees(CourierApi courier);

    @Test
    @DisplayName("2 sztuki: opłata brutto 15.38 i opis z dokładną stawką VAT")
    void twoItemsPayGross() {
        assertEquals(new FeeQuote(new BigDecimal("15.38"), "w tym 23% VAT"), newFees(courier).fee(2, new BigDecimal("4.0")));
    }

    /** Łapie {@code >} zamiast {@code >=} przy wprowadzaniu stałej progu. */
    @Test
    @DisplayName("3 sztuki: darmowa dostawa, kurier nie jest pytany")
    void threeItemsShipForFree() {
        assertEquals(new FeeQuote(new BigDecimal("0.00"), "darmowa dostawa"), newFees(courier).fee(3, new BigDecimal("4.0")));
        assertEquals(0, calls);
    }

    @Test
    @DisplayName("dwie awarie kuriera: trzecia próba się udaje")
    void retriesUpToThreeTimes() {
        failuresLeft = 2;
        assertEquals(new BigDecimal("15.38"), newFees(courier).fee(1, new BigDecimal("4.0")).gross());
        assertEquals(3, calls);
    }

    /** Łapie pomylenie dwóch trójek (np. jedna wspólna stała i zmiana jej wartości dla jednej z reguł). */
    @Test
    @DisplayName("trzy awarie kuriera: wyjątek po dokładnie trzech próbach")
    void givesUpAfterThreeAttempts() {
        failuresLeft = 3;
        assertThrows(IllegalStateException.class, () -> newFees(courier).fee(1, new BigDecimal("4.0")));
        assertEquals(3, calls);
    }

    @Test
    @DisplayName("dokładnie 30 kg wolno, 30.01 kg już nie")
    void weightLimit() {
        assertEquals(new BigDecimal("15.38"), newFees(courier).fee(1, new BigDecimal("30")).gross());
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> newFees(courier).fee(1, new BigDecimal("30.01")));
        assertEquals("paczka cięższa niż 30 kg: 30.01", error.getMessage());
    }
}
