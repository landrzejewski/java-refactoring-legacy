package pl.training.workshop.m4.s07_movemethod.step2;

/**
 * Krok 2 (rozwiązanie): Move Method remainingSeats do Screening jako freeSeatsWithout(Integer).
 *
 * <p>Co się zmieniło: BookingPrinter nie ma już prywatnych metod. Zostaje koordynatorem wydruku:
 * składa tekst z tego, co wiedzą Booking i Screening. print sięga do obu obiektów, ale jej zadaniem
 * jest złożenie całości, więc nie przenosimy jej nigdzie (Feature Envy to sygnał, nie nakaz).
 *
 * <p>Pułapka tego kroku: typ parametru zostaje {@code Integer}. "Posprzątanie" go na int przy
 * przenoszeniu skompilowałoby się, ale {@code free.remove(seat)} wybrałoby remove(int index)
 * i usuwało miejsce o tym indeksie, a nie o tym numerze. Bez zmian: wydruk.
 */
public final class BookingPrinter {
    public String print(Booking booking) {
        return "Rezerwacja " + booking.id() + "\n"
                + booking.screening().headline() + "\n"
                + "Miejsce: " + booking.seat() + "\n"
                + "Pozostale wolne: " + booking.screening().freeSeatsWithout(booking.seat()) + "\n";
    }
}
