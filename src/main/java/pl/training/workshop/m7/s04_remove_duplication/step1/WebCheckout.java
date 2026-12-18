package pl.training.workshop.m7.s04_remove_duplication.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Krok 1: ten sam zapis co w pozostałych kanałach (nazwy, kolejność działań, warunek {@code >= 10}),
 * ale nadal na {@code double}. Zamiana typu na {@code BigDecimal} zmienia wynik o grosz dla części koszyków,
 * więc nie jest ujednoliceniem zapisu, tylko zmianą zachowania - robimy ją osobno (krok 2).
 */
public class WebCheckout implements Checkout {

    @Override
    public BigDecimal total(List<CartLine> lines) {
        double amount = 0;
        int quantity = 0;
        for (CartLine line : lines) {
            amount += line.price().doubleValue() * line.quantity();
            quantity += line.quantity();
        }
        if (quantity >= 10) {
            amount = amount - Math.round(amount * 5) / 100.0;
        }
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }
}
