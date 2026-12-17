package pl.training.exercises.m4.ex03_restaurant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Zachowanie księgi rezerwacji. Te same testy uruchamia {@link RestaurantTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link ReservationBook} i {@link Reservation}.
 */
abstract class RestaurantContract {

    static final LocalDateTime TUESDAY_SIX_PM = LocalDateTime.of(2026, 3, 10, 18, 0);

    protected abstract ReservationBook newRestaurant();

    ReservationBook book;

    @BeforeEach
    void openRestaurant() {
        book = newRestaurant();
    }

    private boolean canReserve(int people, LocalDateTime start) {
        return book.freeTables(people, start).contains(1);
    }

    @Test
    void reservationGetsNextNumberAndKeepsData() {
        book.addTable(1, 4, false);
        book.addTable(2, 2, false);

        Reservation first = book.reserve(1, "Kowalski", 3, TUESDAY_SIX_PM);
        Reservation second = book.reserve(2, "Nowak", 2, TUESDAY_SIX_PM);

        assertEquals(new Reservation("R1", 1, "Kowalski", 3, TUESDAY_SIX_PM), first);
        assertEquals(new Reservation("R2", 2, "Nowak", 2, TUESDAY_SIX_PM), second);
        assertEquals(List.of(first), book.reservations(1));
        assertEquals(List.of(second), book.reservations(2));
    }

    @Test
    void freeTablesAreListedInOrderOfAdding() {
        book.addTable(3, 6, false);
        book.addTable(1, 2, false);
        book.addTable(4, 4, true);
        book.addTable(2, 4, false);

        assertEquals(List.of(1, 2), book.freeTables(2, TUESDAY_SIX_PM));
        assertEquals(List.of(3, 4, 2), book.freeTables(3, LocalDateTime.of(2026, 6, 10, 18, 0)));
    }

    @ParameterizedTest(name = "stolik {0}-osobowy, {1} os. -> {2}")
    @CsvSource({
            "4, 0, false",
            "4, 1, true",
            "4, 4, true",
            "4, 5, false",
            "5, 1, true",
            "6, 2, false",
            "6, 3, true",
            "6, 6, true",
            "6, 7, false",
            "8, 3, false",
            "8, 4, true"})
    void tableMustFitGuestsAndLargeTableNeedsAtLeastHalf(int seats, int people, boolean expected) {
        book.addTable(1, seats, false);

        assertEquals(expected, canReserve(people, TUESDAY_SIX_PM));
    }

    @ParameterizedTest(name = "godzina {0} -> {1}")
    @CsvSource({
            "11:59, false",
            "12:00, true",
            "20:00, true",
            "20:01, false"})
    void reservationStartsBetweenOpeningAndLastSeating(String time, boolean expected) {
        book.addTable(1, 4, false);

        assertEquals(expected, canReserve(2, LocalDateTime.parse("2026-03-10T" + time)));
    }

    @ParameterizedTest(name = "ogródek {0} -> {1}")
    @CsvSource({
            "2026-04-30, false",
            "2026-05-01, true",
            "2026-09-30, true",
            "2026-10-01, false"})
    void outdoorTableOnlyFromMayToSeptember(String day, boolean expected) {
        book.addTable(1, 4, true);

        assertEquals(expected, canReserve(2, LocalDateTime.parse(day + "T18:00")));
    }

    @Test
    void indoorTableAllYearRound() {
        book.addTable(1, 4, false);

        assertEquals(true, canReserve(2, LocalDateTime.of(2026, 1, 15, 18, 0)));
        assertEquals(true, canReserve(2, LocalDateTime.of(2026, 7, 15, 18, 0)));
    }

    @ParameterizedTest(name = "rezerwacja o 18:00, nowa o {0} -> {1}")
    @CsvSource({
            "16:00, true",
            "16:01, false",
            "18:00, false",
            "19:59, false",
            "20:00, true"})
    void visitTakesTwoHoursAndBackToBackIsAllowed(String time, boolean expected) {
        book.addTable(1, 4, false);
        book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM);

        assertEquals(expected, canReserve(2, LocalDateTime.parse("2026-03-10T" + time)));
    }

    @Test
    void reservationOnOtherTableDoesNotBlock() {
        book.addTable(1, 4, false);
        book.addTable(2, 4, false);
        book.reserve(2, "Kowalski", 2, TUESDAY_SIX_PM);

        assertEquals(List.of(1), book.freeTables(2, TUESDAY_SIX_PM));
    }

    @Test
    void unavailableTableIsRejectedAndNothingIsSaved() {
        book.addTable(1, 4, false);

        IllegalStateException rejected = assertThrows(IllegalStateException.class,
                () -> book.reserve(1, "Kowalski", 5, TUESDAY_SIX_PM));

        assertEquals("Stolik 1 nie jest dostepny 2026-03-10T18:00", rejected.getMessage());
        assertEquals(List.of(), book.reservations(1));
        assertEquals("R1", book.reserve(1, "Kowalski", 4, TUESDAY_SIX_PM).id());
    }

    @Test
    void secondReservationForTakenSlotIsRejected() {
        book.addTable(1, 4, false);
        book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM);

        assertThrows(IllegalStateException.class, () -> book.reserve(1, "Nowak", 2, TUESDAY_SIX_PM.plusHours(1)));
        assertEquals(1, book.reservations(1).size());
    }

    @Test
    void unknownTableIsRejected() {
        book.addTable(1, 4, false);

        IllegalArgumentException reserve = assertThrows(IllegalArgumentException.class,
                () -> book.reserve(9, "Kowalski", 2, TUESDAY_SIX_PM));
        IllegalArgumentException list = assertThrows(IllegalArgumentException.class, () -> book.reservations(9));

        assertEquals("Nie ma stolika 9", reserve.getMessage());
        assertEquals("Nie ma stolika 9", list.getMessage());
    }

    @ParameterizedTest(name = "gość \"{0}\"")
    @NullSource
    @ValueSource(strings = {"", "   "})
    void guestNameIsRequired(String guest) {
        book.addTable(1, 4, false);

        IllegalArgumentException rejected = assertThrows(IllegalArgumentException.class,
                () -> book.reserve(1, guest, 2, TUESDAY_SIX_PM));

        assertEquals("Brak nazwiska goscia", rejected.getMessage());
    }

    @Test
    void tableNumberMustBeUnique() {
        book.addTable(1, 4, false);

        IllegalArgumentException duplicate = assertThrows(IllegalArgumentException.class,
                () -> book.addTable(1, 2, true));

        assertEquals("Stolik 1 juz istnieje", duplicate.getMessage());
        assertEquals(List.of(1), book.freeTables(4, TUESDAY_SIX_PM));
    }

    @Test
    void cancellationFreesTheSlotAndRemovesOnlyThatReservation() {
        book.addTable(1, 4, false);
        Reservation lunch = book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM.withHour(13));
        Reservation dinner = book.reserve(1, "Nowak", 2, TUESDAY_SIX_PM);

        book.cancel(dinner.id());

        assertEquals(List.of(lunch), book.reservations(1));
        assertEquals(List.of(1), book.freeTables(2, TUESDAY_SIX_PM));
    }

    @Test
    void cancelledNumberIsNotReused() {
        book.addTable(1, 4, false);
        Reservation first = book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM);

        book.cancel(first.id());

        assertEquals("R2", book.reserve(1, "Nowak", 2, TUESDAY_SIX_PM).id());
    }

    @Test
    void unknownOrAlreadyCancelledReservationIsRejected() {
        book.addTable(1, 4, false);
        Reservation reservation = book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM);
        book.cancel(reservation.id());

        IllegalArgumentException twice = assertThrows(IllegalArgumentException.class,
                () -> book.cancel(reservation.id()));

        assertEquals("Nie ma rezerwacji R1", twice.getMessage());
        assertThrows(IllegalArgumentException.class, () -> book.cancel("R99"));
    }

    @Test
    void reservationsAreListedInOrderOfBooking() {
        book.addTable(1, 4, false);
        Reservation evening = book.reserve(1, "Kowalski", 2, TUESDAY_SIX_PM);
        Reservation noon = book.reserve(1, "Nowak", 2, TUESDAY_SIX_PM.withHour(12));

        assertEquals(List.of(evening, noon), book.reservations(1));
    }
}
