package pl.training.workshop.m3.s02c_lsp.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s02c_lsp.Wallet;

/**
 * Krok 3: portfel wie, które środki można wydać, w chwili ich dodania. {@code pay} pracuje na typie
 * {@link SpendableCredit} i nie sprawdza konkretnych klas - nowy rodzaj środków nie zmieni tej metody.
 */
public final class CustomerCredits implements Wallet {
    private final List<BalanceView> all = new ArrayList<>();
    private final List<SpendableCredit> spendable = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CustomerCredits() {
    }

    @Override
    public void addStoreCredit(String id, BigDecimal amount) {
        StoreCredit credit = new StoreCredit(id, amount);
        all.add(credit);
        spendable.add(credit);
    }

    @Override
    public void addLockedBonus(String id, BigDecimal amount) {
        all.add(new LockedBonusCredit(id, amount));
    }

    @Override
    public BigDecimal totalBalance() {
        BigDecimal total = BigDecimal.ZERO;
        for (BalanceView credit : all) {
            total = total.add(credit.balance());
        }
        return total;
    }

    @Override
    public BigDecimal pay(BigDecimal amount) {
        BigDecimal rest = amount;
        for (SpendableCredit credit : spendable) {
            BigDecimal part = rest.min(credit.balance());
            if (part.signum() > 0) {
                credit.spend(part);
                rest = rest.subtract(part);
            }
        }
        return rest;
    }
}
