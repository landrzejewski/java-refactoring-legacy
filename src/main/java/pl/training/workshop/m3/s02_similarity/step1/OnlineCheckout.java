package pl.training.workshop.m3.s02_similarity.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Krok 1: Inline Method. Ciało {@code ServiceFee.of} wróciło do wywołującego, z argumentami
 * podstawionymi wprost: rodzaj to {@code ONLINE_BOOKING}, liczba sztuk to liczba biletów.
 * <p>Co widać: warunek porównuje stałą z nią samą, więc jest zawsze prawdziwy, a gałąź z 3.00 jest
 * martwa. Kod jest chwilowo brzydszy i powtórzony w {@link RefundDesk}. To bezpieczny etap
 * rozdzielania reguł, a nie cel. Zachowanie bez zmian, sprzątanie w kroku 2.
 */
public final class OnlineCheckout {
    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal perUnit = ServiceFee.Kind.ONLINE_BOOKING == ServiceFee.Kind.ONLINE_BOOKING
                ? new BigDecimal("2.00") : new BigDecimal("3.00");
        return tickets.add(perUnit.multiply(BigDecimal.valueOf(ticketPrices.size()))
                .setScale(2, RoundingMode.HALF_UP));
    }
}
