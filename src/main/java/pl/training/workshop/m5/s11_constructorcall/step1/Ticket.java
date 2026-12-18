package pl.training.workshop.m5.s11_constructorcall.step1;

/**
 * Krok 1 sceny s11: bez zmian. Baza nadal woła metodę nadpisywalną w konstruktorze.
 *
 * Naprawa z tego kroku jest lokalna, w {@link VipTicket}; ostrzeżenie {@code this-escape} zostaje.
 */
public class Ticket {
    private final String seat;
    private final String label;

    public Ticket(String seat) {
        this.seat = seat;
        // nadal wywołanie metody nadpisywalnej w konstruktorze
        this.label = describe();
    }

    protected String describe() {
        return "Miejsce " + seat;
    }

    public final String label() {
        return label;
    }
}
