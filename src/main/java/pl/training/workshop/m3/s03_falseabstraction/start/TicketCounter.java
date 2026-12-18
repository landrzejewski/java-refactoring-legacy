package pl.training.workshop.m3.s03_falseabstraction.start;

import java.math.BigDecimal;

/**
 * Kasa biletowa: cena jednego biletu na seans danego formatu, z rabatem porannym i dopłatą za
 * okulary 3D. Do wspólnej {@link Pricing} podaje {@code quantity = 1} i {@code pass = false}, czyli
 * argumenty, które dla biletu nic nie znaczą.
 */
public final class TicketCounter {
    private final Pricing pricing = new Pricing();

    public BigDecimal ticket(String format, boolean morning, boolean ownGlasses) {
        return pricing.price(format, 1, false, morning, ownGlasses);
    }
}
