package pl.training.workshop.m5.s04_extractsuperclass.step3;

import java.time.LocalDateTime;

/**
 * Krok 3 sceny s04 (rozwiązanie): wspólny algorytm w nadklasie.
 *
 * Co się zmieniło: warunek kolizji z {@link HallPlanner} wydzielony (Extract Method) i przeniesiony
 * tutaj (Move Method) jako {@code overlaps}. Metoda jest {@code final}, bo algorytm ma być jeden dla
 * wszystkich rezerwacji. Abstrakcyjne {@code name()} to punkt rozszerzenia: podklasy podają tylko nazwę
 * do opisu kolizji.
 *
 * Zachowanie bez zmian, w tym przypadek styku: {@code isBefore} jest ostre, więc koniec o 20:00 i
 * początek o 20:00 to nie kolizja.
 */
public abstract class HallBooking {
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    protected HallBooking(String hall, LocalDateTime start, int minutes) {
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
    }

    public String hall() {
        return hall;
    }

    public LocalDateTime start() {
        return start;
    }

    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }

    public abstract String name();

    // przeniesione w kroku 3 z HallPlanner: jedna kopia warunku zamiast trzech
    public final boolean overlaps(HallBooking other) {
        return hall.equals(other.hall) && start.isBefore(other.end()) && other.start.isBefore(end());
    }
}
