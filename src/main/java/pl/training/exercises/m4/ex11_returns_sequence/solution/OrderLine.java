package pl.training.exercises.m4.ex11_returns_sequence.solution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

/**
 * Rozwiązanie: pozycja zamówienia z prywatnym stanem. Odpowiada na pytania o swoje dane (ile można zwrócić,
 * czy minął termin, ile kosztuje zwracana część) i sama zapisuje zwrot.
 */
class OrderLine {
    private static final Period RETURN_PERIOD = Period.ofDays(14);

    private final String email;
    private final int quantity;
    private final BigDecimal paidUnitPrice;
    private final LocalDate deliveredAt;
    private int returned;

    OrderLine(String email, int quantity, BigDecimal paidUnitPrice, LocalDate deliveredAt) {
        this.email = email;
        this.quantity = quantity;
        this.paidUnitPrice = paidUnitPrice;
        this.deliveredAt = deliveredAt;
    }

    String email() {
        return email;
    }

    boolean canReturn(int requested) {
        return requested > 0 && requested <= quantity - returned;
    }

    boolean isWithinReturnPeriod(LocalDate today) {
        return deliveredAt.plus(RETURN_PERIOD).isAfter(today);
    }

    BigDecimal valueOf(int returnedQuantity) {
        return paidUnitPrice.multiply(BigDecimal.valueOf(returnedQuantity));
    }

    void registerReturn(int returnedQuantity) {
        returned += returnedQuantity;
    }
}
