package pl.training.workshop.m3.s02c_lsp.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02c_lsp.InsufficientCreditException;

/**
 * Krok 2: zdolność „można wydać” jako osobny typ. Kontrakt {@code spend}:
 * <ul>
 *   <li>warunek wstępny: kwota dodatnia i nie większa niż saldo;</li>
 *   <li>warunek końcowy: saldo zmniejsza się dokładnie o kwotę;</li>
 *   <li>niezmiennik: saldo nigdy nie jest ujemne; za dużą kwotę odrzuca {@link InsufficientCreditException}.</li>
 * </ul>
 * Każda implementacja musi przejść test kontraktowy {@code SpendableCreditContract}.
 */
public interface SpendableCredit extends BalanceView {
    void spend(BigDecimal amount);
}
