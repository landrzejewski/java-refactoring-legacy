package pl.training.exercises.m8.ex05_codemod_billing;

import java.math.BigDecimal;

/** Bramka rozliczeń. Stara metoda z flagami jest przestarzała - migrujemy na metody nazwane. */
public interface Billing {
    /**
     * @deprecated flagi w parametrach są nieczytelne; {@code charge(a, m, true, false)} to
     *             {@link #chargeCaptured(String, BigDecimal)}. Inne kombinacje flag migrują osobno.
     */
    @Deprecated
    void charge(String account, BigDecimal amount, boolean capture, boolean recurring);

    /** Obciążenie z natychmiastowym pobraniem środków - to samo co {@code charge(account, amount, true, false)}. */
    void chargeCaptured(String account, BigDecimal amount);
}
