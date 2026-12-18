package pl.training.workshop.m3.s02c_lsp.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m3.s02c_lsp.SpendableView;

/**
 * Lista podtypów typu bazowego z metodą {@code spend} - wejście testu kontraktowego. Każdy nowy podtyp dopisz
 * tutaj, żeby objął go ten sam zestaw testów. Obiekty są widziane wyłącznie przez typ bazowy.
 * Punkt wejścia używany przez testy - nie zmieniaj sygnatury.
 */
public final class CreditTypes {

    private CreditTypes() {
    }

    public static List<SpendableView> spendableSubtypes(BigDecimal initialBalance) {
        List<StoreCredit> subtypes = List.of(
                new StoreCredit("SC1", initialBalance),
                new LockedBonusCredit("BONUS1", initialBalance));
        return subtypes.stream().map(CreditTypes::view).toList();
    }

    private static SpendableView view(StoreCredit credit) {
        return new SpendableView() {
            @Override
            public String type() {
                return credit.getClass().getSimpleName();
            }

            @Override
            public BigDecimal balance() {
                return credit.balance();
            }

            @Override
            public void spend(BigDecimal amount) {
                credit.spend(amount);
            }
        };
    }
}
