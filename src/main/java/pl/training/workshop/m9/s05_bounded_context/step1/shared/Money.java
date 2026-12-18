package pl.training.workshop.m9.s05_bounded_context.step1.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Kwota w złotych z dokładnością do grosza. Należy do wspólnego jądra (shared kernel, slajd 9.5):
 * używają jej katalog i księgowość. Wspólne jądro ma być jak najmniejsze, bo jego zmiana dotyczy wszystkich.
 */
public record Money(BigDecimal amount) {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(String amount) {
        return new Money(new BigDecimal(amount));
    }

    public static Money of(BigDecimal amount) {
        return new Money(amount);
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money times(int quantity) {
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
    }

    /** Część kwoty, np. VAT: zaokrąglenie do grosza połówkowo w górę. */
    public Money percent(BigDecimal rate) {
        return new Money(amount.multiply(rate));
    }

    public Money negate() {
        return new Money(amount.negate());
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
