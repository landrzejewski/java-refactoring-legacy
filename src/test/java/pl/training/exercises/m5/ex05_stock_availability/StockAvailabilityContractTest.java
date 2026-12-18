package pl.training.exercises.m5.ex05_stock_availability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import pl.training.exercises.m5.ex05_stock_availability.solution.StockAvailability;

/**
 * Test kontraktowy roli {@code StockAvailability} (tylko solution): {@code implements} gwarantuje sygnatury, a ten
 * zestaw sprawdza zachowanie - dla magazynu i dla fake'a. Fake, który przechodzi testy serwisu, ale nie zmniejsza
 * stanu przy rezerwacji, odpada tutaj.
 */
abstract class StockAvailabilityContractTest {

    /** Hook: implementacja z 4 sztukami {@code KB-01}. */
    protected abstract StockAvailability withFourKeyboards();

    @Test
    void unknownSkuHasNothingAvailable() {
        assertEquals(0, withFourKeyboards().available("XX-9"));
    }

    @Test
    void reserveReducesAvailable() {
        StockAvailability stock = withFourKeyboards();
        stock.reserve("ZAM-1", "KB-01", 3);
        assertEquals(1, stock.available("KB-01"));
    }

    @Test
    void reserveOverAvailableFailsAndChangesNothing() {
        StockAvailability stock = withFourKeyboards();
        var error = assertThrows(IllegalStateException.class, () -> stock.reserve("ZAM-1", "KB-01", 5));
        assertEquals("insufficient stock for KB-01", error.getMessage());
        assertEquals(4, stock.available("KB-01"));
    }

    @Test
    void hasAtLeastUsesOnlyRoleOperations() {
        StockAvailability stock = withFourKeyboards();
        assertEquals(true, stock.hasAtLeast("KB-01", 4));
        assertEquals(false, stock.hasAtLeast("KB-01", 5));
    }
}
