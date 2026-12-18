package pl.training.workshop.m8.s04_shadowlimits.step1;

import pl.training.workshop.m8.s04_shadowlimits.BookingRequest;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: Extract Interface - efekty przez port {@link Effects} zamiast {@code Infrastructure}.
 * <p>
 * Co się zmieniło: typ parametru konstruktora i pola, a wywołania {@code infra.*} stały się
 * {@code effects.*}. Co bez zmian: obliczenie, kolejność efektów i treść maila (z błędną kwotą).
 * <p>
 * To refaktoryzacja przygotowawcza: z prawdziwym adapterem zachowanie, także błędne, jest takie
 * samo. Zysk to szew, w który następny krok podepnie nagrywarkę zamiast prawdziwych efektów.
 */
public final class NewBookingFlow {
    private static final Money TICKET_2D = Money.of("25.00");
    private static final Money ONLINE_FEE = Money.of("2.00");

    private final Effects effects;

    public NewBookingFlow(Effects effects) {
        this.effects = effects;
    }

    public String book(BookingRequest request) {
        Money tickets = TICKET_2D.times(request.tickets());
        Money total = tickets.plus(ONLINE_FEE.times(request.tickets()));
        effects.charge(request.card(), total); // ta sama kolejność efektów co w start
        effects.save(request.title() + ";" + request.email() + ";" + request.tickets() + ";" + total);
        effects.sendMail(request.email(),
                "Bilety " + request.title() + " x" + request.tickets() + ", zaplacono " + tickets);
        return "OK " + total;
    }
}
