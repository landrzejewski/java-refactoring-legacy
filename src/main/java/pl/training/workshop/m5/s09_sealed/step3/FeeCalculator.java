package pl.training.workshop.m5.s09_sealed.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 3: wyczerpujący {@code switch} po zamkniętej hierarchii, BEZ {@code default}. Nowy podtyp w
 * {@code permits} da błąd kompilacji tutaj, a nie {@code IllegalArgumentException} u klienta.
 */
public class FeeCalculator {
    static final BigDecimal CARD_RATE = new BigDecimal("0.015");
    static final BigDecimal TRANSFER_FEE = new BigDecimal("1.00");

    public BigDecimal fee(PaymentMethod method, BigDecimal amount) {
        return switch (method) {
            case Card card -> amount.multiply(CARD_RATE).setScale(2, RoundingMode.HALF_UP);
            case Transfer transfer -> TRANSFER_FEE;
            case Blik blik -> BigDecimal.ZERO;
        };
    }
}
