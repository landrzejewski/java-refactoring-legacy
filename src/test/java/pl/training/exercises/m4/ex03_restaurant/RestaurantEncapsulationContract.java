package pl.training.exercises.m4.ex03_restaurant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Wszystkie testy {@link RestaurantContract} plus kontrola hermetyzacji kolekcji: lista zwrócona przez
 * {@link ReservationBook#reservations(int)} nie może zmienić stanu restauracji.
 * Kod startowy celowo jej nie spełnia. Po kroku 4 z README zmień w {@link RestaurantTest}
 * {@code class Start extends RestaurantContract} na {@code class Start extends RestaurantEncapsulationContract}.
 */
abstract class RestaurantEncapsulationContract extends RestaurantContract {

    @Test
    void addingToReturnedListDoesNotBypassRules() {
        book.addTable(1, 4, false);
        Reservation forged = new Reservation("X1", 1, "Nowak", 12, LocalDateTime.of(2026, 3, 10, 3, 0));

        try {
            book.reservations(1).add(forged);
        } catch (UnsupportedOperationException expected) {
            // lista tylko do odczytu też jest w porządku
        }

        assertEquals(List.of(), book.reservations(1));
        assertEquals(List.of(1), book.freeTables(2, TUESDAY_SIX_PM));
    }

    @Test
    void clearingReturnedListDoesNotCancelReservations() {
        book.addTable(1, 4, false);
        Reservation reservation = book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM);

        try {
            book.reservations(1).clear();
        } catch (UnsupportedOperationException expected) {
            // lista tylko do odczytu też jest w porządku
        }

        assertEquals(List.of(reservation), book.reservations(1));
        assertEquals(List.of(), book.freeTables(2, TUESDAY_SIX_PM));
    }
}
