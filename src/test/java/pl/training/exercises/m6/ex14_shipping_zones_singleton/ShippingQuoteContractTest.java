package pl.training.exercises.m6.ex14_shipping_zones_singleton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Koszt wysyłki zapisany przed wprowadzeniem Singletona. Wspólne dla start (Twój kod) i solution.
 * Pomiar liczby wczytań tabeli jest w {@code StartTest} (przed) i {@code SolutionTest} (po).
 */
abstract class ShippingQuoteContractTest {

    protected abstract ShippingQuote newCalculator();

    /** Hook: kalkulator z tabelą stref podaną w teście albo {@code null}, gdy wariant nie ma takiego konstruktora. */
    protected ShippingQuote calculatorWith(ShippingZones zones) {
        return null;
    }

    @Test
    @DisplayName("koszt według strefy z pierwszej cyfry kodu pocztowego")
    void costByZone() {
        ShippingQuote calculator = newCalculator();
        assertEquals(new BigDecimal("9.99"), calculator.cost("00-950"));
        assertEquals(new BigDecimal("12.99"), calculator.cost("50-001"));
        assertEquals(new BigDecimal("14.99"), calculator.cost("80-180"));
    }

    @Test
    @DisplayName("kod spoza tabeli: IllegalArgumentException z kodem w komunikacie")
    void unknownPrefixIsRejected() {
        var error = assertThrows(IllegalArgumentException.class, () -> newCalculator().cost("99-999"));
        assertEquals("no shipping zone for postal code 99-999", error.getMessage());
    }

    @Test
    @DisplayName("null i pusty kod: IllegalArgumentException, a nie NPE")
    void malformedPostalCodeIsRejected() {
        var forNull = assertThrows(IllegalArgumentException.class, () -> newCalculator().cost(null));
        assertEquals("malformed postal code: null", forNull.getMessage());
        var forEmpty = assertThrows(IllegalArgumentException.class, () -> newCalculator().cost(""));
        assertEquals("malformed postal code: ", forEmpty.getMessage());
    }

    @Test
    @DisplayName("darmowa wysyłka do strefy działa w koszyku, który ją włączył")
    void freeShippingAppliesToOwnCart() {
        ShippingQuote calculator = newCalculator();
        calculator.freeShippingTo("B");
        assertEquals(new BigDecimal("0.00"), calculator.cost("50-001"));
        assertEquals(new BigDecimal("9.99"), calculator.cost("00-950"));
    }

    /**
     * Łapie: enum-singleton z zachowaną metodą {@code setPrice}. Tabela jest teraz wspólna, więc promocja
     * jednego koszyka zmienia cenę wszystkim (slajd: bezpieczne tylko dla obiektu niezmiennego).
     */
    @Test
    @DisplayName("promocja w jednym koszyku nie zmienia ceny w innym")
    void promotionDoesNotLeakToOtherCarts() {
        ShippingQuote campaignCart = newCalculator();
        ShippingQuote regularCart = newCalculator();
        campaignCart.freeShippingTo("B");
        assertEquals(new BigDecimal("12.99"), regularCart.cost("50-001"));
        assertEquals(new BigDecimal("12.99"), newCalculator().cost("50-001"));
    }

    @Test
    @DisplayName("strefy podane w teście, bez wczytywania tabeli (po refaktoryzacji)")
    void calculatorWithTestZones() {
        ShippingZones flat = new ShippingZones() {
            @Override
            public String zoneFor(String postalCode) {
                return "ALL";
            }

            @Override
            public BigDecimal priceFor(String zone) {
                return new BigDecimal("5.00");
            }
        };
        ShippingQuote calculator = calculatorWith(flat);
        assumeTrue(calculator != null, "wariant nie ma jeszcze konstruktora z ShippingZones");
        assertEquals(new BigDecimal("5.00"), calculator.cost("99-999"));
    }
}
