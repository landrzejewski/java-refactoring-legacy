package pl.training.workshop.m3.s02c_lsp;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: środki klienta w sklepie. Bon sklepowy (store credit) można wydać, bonus powitalny jest
 * zablokowany do pierwszego zakupu w pełnej cenie - liczy się do salda, ale nie płaci. Nie zmieniaj.
 */
public interface Wallet {
    void addStoreCredit(String id, BigDecimal amount);

    void addLockedBonus(String id, BigDecimal amount);

    /** Suma wszystkich środków, także zablokowanych. */
    BigDecimal totalBalance();

    /**
     * Płaci środkami w kolejności dodania, pomijając zablokowane. Zwraca kwotę, którą trzeba dopłacić kartą.
     */
    BigDecimal pay(BigDecimal amount);
}
