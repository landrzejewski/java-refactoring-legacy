package pl.training.workshop.m3.s02c_lsp.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s02c_lsp.Wallet;

/**
 * Klient typu bazowego, który musi omijać niezgodny podtyp: {@code instanceof}. Każdy kolejny „specjalny”
 * podtyp to kolejny warunek tutaj - naruszenie LSP łamie też OCP.
 */
public final class CustomerCredits implements Wallet {
    private final List<StoreCredit> credits = new ArrayList<>();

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
        for (StoreCredit credit : credits) {
            total = total.add(credit.balance());
        }
        return total;
    }

    @Override
    public BigDecimal pay(BigDecimal amount) {
        BigDecimal rest = amount;
        for (StoreCredit credit : credits) {
            if (credit instanceof LockedBonusCredit) {
                continue;                                   // podtyp nie dotrzymuje kontraktu - omijamy go
            }
            BigDecimal part = rest.min(credit.balance());
            if (part.signum() > 0) {
                credit.spend(part);
                rest = rest.subtract(part);
            }
        }
        return rest;
    }
}
