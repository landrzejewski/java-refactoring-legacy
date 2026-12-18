package pl.training.workshop.m3.s02c_lsp.step1;

import java.math.BigDecimal;

/**
 * Zablokowany bonus powitalny. Dziedziczy po {@link StoreCredit}, bo „też ma saldo”, ale wzmacnia warunek
 * wstępny {@code spend}: odrzuca KAŻDĄ kwotę, także taką, którą typ bazowy przyjmuje, i to nowym rodzajem
 * błędu. Kompilator tego nie widzi (slajd 3.2 „LSP: przykład naruszenia kontraktu”).
 */
public class LockedBonusCredit extends StoreCredit {

    public LockedBonusCredit(String id, BigDecimal balance) {
        super(id, balance);
    }

    @Override
    public void spend(BigDecimal amount) {
        throw new UnsupportedOperationException("bonus " + id() + " is locked until first full-price order");
    }
}
