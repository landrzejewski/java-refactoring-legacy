package pl.training.workshop.m5.s01_pull_up.step2;

import java.math.BigDecimal;
import java.time.Instant;

import pl.training.workshop.m5.s01_pull_up.PaymentView;

/**
 * Klasa bazowa płatności.
 *
 * <p>Krok 2 (Pull Up Field): kwota ma to samo znaczenie we wszystkich podklasach, więc jest tu - jako pole
 * {@code private}, ustawiane przez {@code super(amount)}, a nie {@code protected}. Razem z nią przyszło
 * {@code total()}, identyczne we wszystkich podklasach.
 */
public abstract class Payment implements PaymentView {
    private final BigDecimal amount;
    protected Instant createdAt;

    protected Payment(BigDecimal amount) {
        this.amount = amount;
    }

    @Override
    public BigDecimal total() {
        return amount;
    }

    @Override
    public Instant createdAt() {
        return createdAt;
    }
}
