package pl.training.workshop.m3.s02c_lsp.step3;

import java.math.BigDecimal;

/**
 * Krok 1: zdolność „ma saldo” jako osobny typ. Klienci, którzy tylko czytają saldo (suma środków), zależą
 * od niego, a nie od typu z {@code spend}.
 */
public interface BalanceView {
    String id();

    BigDecimal balance();
}
