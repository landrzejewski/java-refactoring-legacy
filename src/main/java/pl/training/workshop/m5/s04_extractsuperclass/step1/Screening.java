package pl.training.workshop.m5.s04_extractsuperclass.step1;

import java.time.LocalDateTime;

/**
 * Krok 1 sceny s04: seans dziedziczy po {@link HallBooking}.
 *
 * Co się zmieniło: wspólne pola i akcesory są w nadklasie, a tutaj został tytuł. Publiczny konstruktor
 * ma tę samą sygnaturę i woła {@code super(hall, start, minutes)}, więc kod tworzący seanse się nie zmienia.
 * Koszt: {@code getSuperclass()} i typ deklarujący akcesorów są teraz inne, co widzi refleksja.
 */
public final class Screening extends HallBooking {
    private final String title;

    public Screening(String title, String hall, LocalDateTime start, int minutes) {
        // zmienione w kroku 1: wspólne pola ustawia konstruktor nadklasy
        super(hall, start, minutes);
        this.title = title;
    }

    public String title() {
        return title;
    }
}
