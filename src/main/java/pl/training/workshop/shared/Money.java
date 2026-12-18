package pl.training.workshop.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Kwota w złotych, zawsze ze skalą 2 i zaokrągleniem HALF_UP.
 * Wspólny, nierefaktoryzowany typ wartości warsztatu CineLegacy.
 *
 * <p>Obiekt wartości (Value Object): niezmienny, porównywany po wartości, z działaniami, które zwracają
 * nową kwotę. To odpowiedź na {@code double} w starym {@code CinemaManager}: kwota nie gubi groszy
 * w działaniach, a zaokrąglenie dzieje się w jednym, znanym miejscu (konstruktor). Sceny używają go
 * jako gotowego typu docelowego, np. m2/s02 (zwroty) i m8/s01 (nowy cennik obok starego na double).
 */
public record Money(BigDecimal amount) implements Comparable<Money> {
    public static final Money ZERO = Money.of("0.00");

    public Money {
        Objects.requireNonNull(amount, "amount");
        // Jedna skala dla wszystkich kwot. Dzięki temu equals rekordu działa: BigDecimal.equals
        // porównuje też skalę, a bez tej linii 80.0 i 80.00 byłyby różnymi kwotami.
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    /** Kwota z tekstu, np. {@code Money.of("40.00")}. Tekst, a nie double, żeby nie wnosić błędu binarnego. */
    public static Money of(String amount) {
        return new Money(new BigDecimal(amount));
    }

    /** Kwota w pełnych złotych, np. {@code Money.of(25)} to 25.00. */
    public static Money of(long amount) {
        return new Money(BigDecimal.valueOf(amount));
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public Money times(int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    /** Procent kwoty, np. {@code percent(25)} to 25% tej kwoty, zaokrąglone HALF_UP do groszy. */
    public Money percent(int percent) {
        return new Money(amount
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }

    /** Większa z dwóch kwot, np. {@code refund.max(Money.ZERO)} pilnuje, żeby zwrot nie był ujemny. */
    public Money max(Money other) {
        return compareTo(other) >= 0 ? this : other;
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    /** Zawsze dwa miejsca po przecinku i kropka, np. "80.00". Ten tekst trafia do maili i raportów. */
    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
