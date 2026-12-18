package pl.training.workshop.m3.s02c_lsp;

import java.math.BigDecimal;

/**
 * Widok dla testu kontraktowego: jeden obiekt podtypu oglądany PRZEZ TYP BAZOWY wariantu (w start
 * {@code StoreCredit}, od step2 {@code SpendableCredit}). {@code type()} to prosta nazwa klasy podtypu.
 */
public interface SpendableView {
    String type();

    BigDecimal balance();

    void spend(BigDecimal amount);
}
