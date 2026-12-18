package pl.training.workshop.m4.s09_encapsulate_conditional.step4;

import java.time.LocalDateTime;

/**
 * Krok 4: polityka pyta zamówienie o regułę zwrotu. Nie używa {@code isCancellable}: na granicy okresu
 * obie reguły dają różne wyniki (test {@code exactlyFourteenDaysAfterPayment}).
 */
public class RefundPolicy {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundPolicy() {
    }

    public boolean canRefund(Order order, LocalDateTime now) {
        return order.isRefundable(now);
    }
}
