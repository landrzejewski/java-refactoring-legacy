package pl.training.workshop.m3.s02_similarity.step2;

import java.math.BigDecimal;
import java.util.List;

/**
 * Krok 2: Simplify. Warunek na stałej był zawsze prawdziwy, więc została tylko kwota 2.00. Zniknęło
 * też zaokrąglenie opłaty, bo 2.00 razy liczba całkowita ma już dwa miejsca po przecinku.
 * <p>{@code ServiceFee} usunęliśmy (Safe Delete), bo nikt go już nie używał. Zachowanie bez zmian.
 * Kwota jest jeszcze anonimowa, nazwę dostanie w kroku 3.
 */
public final class OnlineCheckout {
    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return tickets.add(new BigDecimal("2.00").multiply(BigDecimal.valueOf(ticketPrices.size())));
    }
}
