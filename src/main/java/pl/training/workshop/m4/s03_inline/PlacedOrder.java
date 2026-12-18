package pl.training.workshop.m4.s03_inline;

import java.math.BigDecimal;

/** Złożone zamówienie z kwotą do zapłaty i kwotą wpłaconą. Kontrakt sceny - nie zmieniaj. */
public record PlacedOrder(String id, BigDecimal total, BigDecimal paidAmount) {
    public boolean isPaid() {
        return paidAmount.compareTo(total) >= 0;
    }
}
