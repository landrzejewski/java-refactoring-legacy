package pl.training.workshop.m3.s02_similarity.start;

import java.math.BigDecimal;
import java.util.List;

/**
 * Sprzedaż online: suma cen biletów plus opłata rezerwacyjna za każdy bilet.
 * <p>W start opłatę liczy wspólny {@link ServiceFee}, ten sam, z którego korzysta {@link RefundDesk}.
 */
public final class OnlineCheckout {
    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return tickets.add(ServiceFee.of(ServiceFee.Kind.ONLINE_BOOKING, ticketPrices.size()));
    }
}
