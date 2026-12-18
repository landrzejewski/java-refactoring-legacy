package pl.training.workshop.m3.s02c_lsp.step3;

import java.math.BigDecimal;

/**
 * Zablokowany bonus: ma saldo, ale nie da się go wydać - więc NIE jest {@link SpendableCredit} i nie dziedziczy
 * po {@link StoreCredit}. Typ mówi prawdę o zdolnościach; kompilator nie pozwoli przekazać bonusu tam, gdzie
 * potrzebny jest {@code spend}.
 */
public final class LockedBonusCredit implements BalanceView {
    private final String id;
    private final BigDecimal balance;

    public LockedBonusCredit(String id, BigDecimal balance) {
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
}
