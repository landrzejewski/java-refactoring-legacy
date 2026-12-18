package pl.training.workshop.m5.s01_pull_up.step4;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

import pl.training.workshop.m5.s01_pull_up.PaymentView;

/**
 * Klasa bazowa płatności.
 *
 * <p>Krok 2 (Pull Up Field): kwota ma to samo znaczenie we wszystkich podklasach, więc jest tu - jako pole
 * {@code private}, ustawiane przez {@code super(amount)}, a nie {@code protected}. Razem z nią przyszło
 * {@code total()}, identyczne we wszystkich podklasach.
 *
 * <p>Krok 3 (Pull Up Method): {@code describe()} jest jedno, a jedyna różnica - nazwa metody płatności - to
 * abstrakcyjne {@link #method()} nadpisywane w podklasach.
 *
 * <p>Krok 4 (Pull Up Constructor Body): powtarzane w każdym konstruktorze {@code createdAt = clock.instant()}
 * jest w konstruktorze bazowym, a pole stało się {@code private final}. Numeracja ({@code static sequence})
 * celowo zostaje w podklasach: pole statyczne w klasie bazowej byłoby JEDNYM licznikiem dla wszystkich.
 */
public abstract class Payment implements PaymentView {
    private final BigDecimal amount;
    private final Instant createdAt;

    protected Payment(BigDecimal amount, Clock clock) {
        this.amount = amount;
        this.createdAt = clock.instant();
    }

    @Override
    public BigDecimal total() {
        return amount;
    }

    @Override
    public String describe() {
        return method() + ": " + total();
    }

    protected abstract String method();

    @Override
    public Instant createdAt() {
        return createdAt;
    }
}
