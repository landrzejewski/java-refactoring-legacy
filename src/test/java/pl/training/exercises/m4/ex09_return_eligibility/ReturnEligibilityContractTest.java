package pl.training.exercises.m4.ex09_return_eligibility;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Reguła zwrotu, wspólna dla start (Twój kod) i solution. Paczka doręczona 2 maja o 10:00, granica:
 * 1 czerwca, 10:00. Oba miejsca (formularz i etykieta) muszą dawać te same odpowiedzi.
 *
 * @param <I> klasa {@code ReturnItem} wariantu
 */
abstract class ReturnEligibilityContractTest<I> {
    private static final LocalDateTime DELIVERED = LocalDateTime.of(2026, 5, 2, 10, 0);
    private static final LocalDateTime BOUNDARY = DELIVERED.plusDays(30);

    protected abstract I newItem(String sku, LocalDateTime deliveredAt, boolean hygieneOpened);

    protected abstract boolean canReturn(I item, LocalDateTime now);

    protected abstract String label(I item, LocalDateTime now);

    private void assertReturnable(boolean expected, I item, LocalDateTime now) {
        assertEquals(expected, canReturn(item, now));
        assertEquals((expected ? "ETYKIETA ZWROTU " : "BRAK ZWROTU ") + "BUTY-42", label(item, now));
    }

    @Test
    @DisplayName("10 dni po doręczeniu: zwrot możliwy w formularzu i na etykiecie")
    void returnWithinPeriod() {
        assertReturnable(true, newItem("BUTY-42", DELIVERED, false), DELIVERED.plusDays(10));
    }

    /** Łapie {@code !isBefore} zamiast {@code isAfter}: w chwili granicy zwrot już nie przysługuje. */
    @Test
    @DisplayName("dokładnie 30 dni po doręczeniu: już nie, minutę wcześniej jeszcze tak")
    void boundaryIsExclusive() {
        I item = newItem("BUTY-42", DELIVERED, false);
        assertReturnable(false, item, BOUNDARY);
        assertReturnable(true, item, BOUNDARY.minusMinutes(1));
    }

    /** Łapie wyodrębnienie {@code deliveredAt().plusDays(30)} do zmiennej przed sprawdzeniem null. */
    @Test
    @DisplayName("niedoręczona paczka (deliveredAt == null): brak zwrotu, bez NPE")
    void notDeliveredYet() {
        I item = newItem("BUTY-42", null, false);
        assertFalse(assertDoesNotThrow(() -> canReturn(item, DELIVERED)));
        assertEquals("BRAK ZWROTU BUTY-42", assertDoesNotThrow(() -> label(item, DELIVERED)));
    }

    @Test
    @DisplayName("otwarty produkt higieniczny: brak zwrotu nawet w terminie")
    void openedHygieneProduct() {
        assertReturnable(false, newItem("BUTY-42", DELIVERED, true), DELIVERED.plusDays(1));
    }

    @Test
    @DisplayName("zapytanie powtórzone daje ten sam wynik")
    void queryIsRepeatable() {
        I item = newItem("BUTY-42", DELIVERED, false);
        assertTrue(canReturn(item, DELIVERED.plusDays(5)));
        assertTrue(canReturn(item, DELIVERED.plusDays(5)));
    }
}
