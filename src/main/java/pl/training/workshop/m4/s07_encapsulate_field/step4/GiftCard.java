package pl.training.workshop.m4.s07_encapsulate_field.step4;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Krok 4: data ważności nie wycieka. Konstruktor i {@code getExpiresAt} robią kopię {@code Date}, więc
 * zmiana obiektu daty po stronie klienta nie zmienia karty.
 *
 * <p>Typu {@code Date} nie zamieniamy na {@code LocalDate}: eksport zapisuje datę jako chwilę, a
 * {@code LocalDate} zmieniłby format w JSON. To byłaby osobna, uzgodniona zmiana formatu.
 */
public class GiftCard {
    private final String code;
    private BigDecimal balance;
    private final Date expiresAt;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public GiftCard(String code, BigDecimal balance, Date expiresAt) {
        this.code = code;
        this.balance = balance;
        this.expiresAt = new Date(expiresAt.getTime());
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    /** Płatność kartą. Zwraca saldo po płatności. */
    public BigDecimal redeem(BigDecimal amount) {
        balance = balance.subtract(amount);
        return balance;
    }

    /** Zwrot na kartę. Zwraca saldo po zwrocie. */
    public BigDecimal refund(BigDecimal amount) {
        balance = balance.add(amount);
        return balance;
    }

    public Date getExpiresAt() {
        return new Date(expiresAt.getTime());
    }
}
