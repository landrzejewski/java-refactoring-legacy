package pl.training.workshop.m3.s02c_lsp.start;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02c_lsp.InsufficientCreditException;

/**
 * Bon sklepowy. Kontrakt {@code spend} (projektowanie przez kontrakt, Meyer):
 * <ul>
 *   <li>warunek wstępny: kwota dodatnia i nie większa niż saldo;</li>
 *   <li>warunek końcowy: saldo zmniejsza się dokładnie o kwotę;</li>
 *   <li>niezmiennik: saldo nigdy nie jest ujemne; za dużą kwotę odrzuca {@link InsufficientCreditException}.</li>
 * </ul>
 */
public class StoreCredit {
    private final String id;
    private BigDecimal balance;

    public StoreCredit(String id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    public String id() {
        return id;
    }

    public BigDecimal balance() {
        return balance;
    }

    public void spend(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        if (amount.compareTo(balance) > 0) {
            throw new InsufficientCreditException(balance, amount);
        }
        balance = balance.subtract(amount);
    }
}
