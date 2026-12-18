package pl.training.workshop.m5.s09_overloading.start;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s09: klient po migracji na typ bazowy.
 *
 * Kompiluje się bez ostrzeżeń i liczy źle: dla studenta w {@code List<Ticket>} wybiera
 * {@code price(Ticket)}, a {@code alreadyInCart} nie znajduje równego biletu.
 */
public final class Checkout {
    private final PriceList priceList = new PriceList();

    public Money total(List<Ticket> tickets) {
        Money total = Money.ZERO;
        for (Ticket ticket : tickets) {
            // pułapka: ticket ma typ Ticket, więc kompilator zawsze wybiera price(Ticket)
            total = total.plus(priceList.price(ticket));
        }
        return total;
    }

    public boolean alreadyInCart(List<Ticket> cart, Ticket ticket) {
        // contains() woła equals(Object), nie equals(Ticket)
        return cart.contains(ticket);
    }
}
