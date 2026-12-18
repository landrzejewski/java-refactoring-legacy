package pl.training.workshop.m3.s02c_lsp.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02c_lsp.InsufficientCreditException;

/** Bon sklepowy: ma saldo i można go wydać. Kontrakt opisuje {@link SpendableCredit}. */
public class StoreCredit implements SpendableCredit {
    private final String id;
    private BigDecimal balance;

    public StoreCredit(String id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public BigDecimal balance() {
        return balance;
    }

    @Override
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
