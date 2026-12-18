package pl.training.workshop.m5.s11_constructorcall.step1;

/**
 * Krok 1 sceny s11: szybka, lokalna naprawa (prolog konstruktora, Java 25, JEP 513).
 *
 * Co się zmieniło: pole {@code lounge} jest przypisane przed {@code super(seat)}, więc {@code describe()}
 * wywołane z konstruktora bazy widzi już wartość. Zmiana zachowania (zamierzona): etykieta zawiera salonik.
 *
 * Koszt: naprawa jest krucha. Każda następna podklasa musi pamiętać o tej kolejności, a baza nadal
 * woła metodę nadpisywalną. Strukturalna naprawa w kroku 2.
 */
public class VipTicket extends Ticket {
    private final String lounge;

    public VipTicket(String seat, String lounge) {
        // zmienione w kroku 1: przypisanie przed super(...) (prolog konstruktora)
        this.lounge = lounge;
        super(seat);
    }

    @Override
    protected String describe() {
        return super.describe() + " (VIP: " + lounge + ")";
    }
}
