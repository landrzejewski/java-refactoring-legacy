package pl.training.workshop.m5.s05_extract_interface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m5.s05_extract_interface.step3.Billable;

/**
 * Test kontraktowy interfejsu roli {@code Billable} (krok 3, slajd „Mechanika i kontrakt interfejsu”):
 * {@code implements} gwarantuje sygnatury, a zachowanie sprawdza ten zestaw testów, uruchamiany dla każdej
 * implementacji - {@code Product}, {@code DeliveryCharge} i stuba testowego, który ma tylko metody wymagane.
 *
 * <p>Dotyczy tylko kroku 3, bo dopiero tam interfejs ma metodę {@code default}. Stub łapie {@code grossAmount()}
 * napisane z rzutowaniem na {@code Product} albo z {@code instanceof} - metodę {@code default} dostaje każda
 * implementacja, więc może korzystać wyłącznie z operacji interfejsu.
 */
abstract class BillableContractTest {

    /** Hook: implementacja pod testem. */
    protected abstract Billable sample();

    /** Hook: oczekiwane brutto tej implementacji. */
    protected abstract BigDecimal expectedGross();

    @Test
    @DisplayName("brutto = netto * (1 + stawka), do grosza, połówki w górę")
    void grossFollowsNetAndRate() {
        assertEquals(expectedGross(), sample().grossAmount());
    }

    @Test
    @DisplayName("nazwa pozycji nie jest pusta")
    void nameIsNotBlank() {
        assertFalse(sample().name().isBlank());
    }

    @Test
    @DisplayName("netto nieujemne, dwa miejsca po przecinku; stawka podana")
    void netAmountIsMoney() {
        Billable item = sample();
        assertTrue(item.netAmount().signum() >= 0);
        assertEquals(2, item.netAmount().scale());
        assertNotNull(item.vatRate());
    }
}
