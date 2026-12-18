package pl.training.exercises.m7.ex11_shipping_flags;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Zlecenia wysyłki dla każdej kombinacji wyborów z formularza. Wspólne dla start i solution. */
abstract class ShippingContractTest {
    /** Hook wariantu: wysyłka z formularza zamówienia. */
    protected abstract Shipment shipFromForm(Order order, boolean expressChecked, boolean insuranceChecked);

    /** Hook wariantu: odbiór zwrotu. */
    protected abstract Shipment pickupReturn(Order order);

    /** Łapie pomyłkę przy tłumaczeniu flag (np. ubezpieczenie zamiast ekspresu) i zgubioną gałąź ceny. */
    @ParameterizedTest(name = "express={0}, ubezpieczenie={1}")
    @CsvSource({
            "false, false, INPOST,      12.99, STD/ZAM-7",
            "false, true,  INPOST,      16.99, STD/ZAM-7",
            "true,  false, DPD-EXPRESS, 24.90, EXP/ZAM-7",
            "true,  true,  DPD-EXPRESS, 28.90, EXP/ZAM-7"
    })
    @DisplayName("każda kombinacja pól formularza daje to samo zlecenie co dziś")
    void everyFormCombination(boolean express, boolean insured, String carrier, String price, String label) {
        Shipment shipment = shipFromForm(new Order("ZAM-7", new BigDecimal("400.00")), express, insured);
        assertEquals(new Shipment(carrier, new BigDecimal(price), label), shipment);
    }

    @Test
    @DisplayName("ekspres dla zamówienia powyżej 1000 zł jedzie DHL")
    void expensiveExpressGoesWithDhl() {
        Shipment shipment = shipFromForm(new Order("ZAM-8", new BigDecimal("1000.01")), true, false);
        assertEquals("DHL-EXPRESS", shipment.carrier());
    }

    @Test
    @DisplayName("ubezpieczenie: 1% wartości, ale co najmniej 2,00 zł")
    void insuranceHasMinimum() {
        Shipment cheap = shipFromForm(new Order("ZAM-9", new BigDecimal("50.00")), false, true);
        assertEquals(new BigDecimal("14.99"), cheap.price());
    }

    @Test
    @DisplayName("odbiór zwrotu to zwykła przesyłka bez ubezpieczenia")
    void returnPickupIsStandard() {
        assertEquals(new Shipment("INPOST", new BigDecimal("12.99"), "STD/ZAM-7"),
                pickupReturn(new Order("ZAM-7", new BigDecimal("400.00"))));
    }
}
