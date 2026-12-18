package pl.training.workshop.m3.s02_similarity.step3;

import java.math.BigDecimal;
import java.util.List;

/**
 * Krok 3 (rozwiązanie): Extract Constant u właściciela reguły. Opłata rezerwacyjna to
 * {@link #BOOKING_FEE_PER_TICKET}, prywatna stała sprzedaży online.
 * <p>Dlaczego nie we wspólnej klasie: ta kwota zmienia się z powodów sprzedaży (promocje, konkurencja)
 * i nie ma nic wspólnego z potrąceniem przy zwrocie. Gdy marketing zniesie opłatę, edytuje tylko tę
 * klasę.
 * <p>Kompromis: {@link RefundDesk} ma podobnie wyglądającą stałą i podobny wzór. To świadome
 * powtórzenie kodu, a nie wiedzy.
 */
public final class OnlineCheckout {
    private static final BigDecimal BOOKING_FEE_PER_TICKET = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return tickets.add(BOOKING_FEE_PER_TICKET.multiply(BigDecimal.valueOf(ticketPrices.size())));
    }
}
