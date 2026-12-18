package pl.training.workshop.m4.s07_movemethod;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Stabilne wejście testu: z niego każdy wariant buduje własne Screening i Booking.
 * Te typy zmieniają się w trakcie sceny, więc mieszkają w pakietach start i stepN,
 * a test potrzebuje jednego opisu rezerwacji dla wszystkich wariantów.
 *
 * @param freeSeats numery wolnych miejsc w kolejności ze starego systemu (nie zawsze rosnącej)
 * @param seat      zarezerwowane miejsce; {@code Integer}, tak jak w Booking
 */
public record BookingData(String id, String title, int format, LocalDateTime start, int hall,
                          List<Integer> freeSeats, Integer seat) {
}
