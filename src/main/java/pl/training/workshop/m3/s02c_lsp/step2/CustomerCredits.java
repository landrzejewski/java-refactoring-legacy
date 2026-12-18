package pl.training.workshop.m3.s02c_lsp.step2;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s02c_lsp.Wallet;

/**
 * Krok 2: hierarchia mówi prawdę, ale portfel trzyma jeszcze jedną listę mieszaną i pyta o zdolność
 * {@code instanceof SpendableCredit}. Usuniemy to w kroku 3.
 */
public final class CustomerCredits implements Wallet {
    private final List<BalanceView> credits = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CustomerCredits() {
    }

    @Override
    public void addStoreCredit(String id, BigDecimal amount) {
        credits.add(new StoreCredit(id, amount));
    }

    @Override
    public void addLockedBonus(String id, BigDecimal amount) {
        credits.add(new LockedBonusCredit(id, amount));
    }

    @Override
    public BigDecimal totalBalance() {
        BigDecimal total = BigDecimal.ZERO;
        for (BalanceView credit : credits) {
            total = total.add(credit.balance());
        }
        return total;
    }

    @Override
    public BigDecimal pay(BigDecimal amount) {
        BigDecimal rest = amount;
        for (BalanceView credit : credits) {
            if (credit instanceof SpendableCredit spendable) {
                BigDecimal part = rest.min(spendable.balance());
                if (part.signum() > 0) {
                    spendable.spend(part);
                    rest = rest.subtract(part);
                }
            }
        }
        return rest;
    }
}
