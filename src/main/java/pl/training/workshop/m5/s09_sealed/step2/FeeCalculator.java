package pl.training.workshop.m5.s09_sealed.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Opłata operatora za przyjęcie płatności. Sygnatura {@code fee(PaymentMethod, BigDecimal)} - nie zmieniaj. */
public class FeeCalculator {
    static final BigDecimal CARD_RATE = new BigDecimal("0.015");
    static final BigDecimal TRANSFER_FEE = new BigDecimal("1.00");

    public BigDecimal fee(PaymentMethod method, BigDecimal amount) {
        if (method instanceof Card) {
            return amount.multiply(CARD_RATE).setScale(2, RoundingMode.HALF_UP);
        } else if (method instanceof Transfer) {
            return TRANSFER_FEE;
        } else if (method instanceof Blik) {
            return BigDecimal.ZERO;
        }
        // nowa metoda płatności trafi tu dopiero w czasie działania
        throw new IllegalArgumentException("unsupported payment method: " + method.getClass().getSimpleName());
    }
}
