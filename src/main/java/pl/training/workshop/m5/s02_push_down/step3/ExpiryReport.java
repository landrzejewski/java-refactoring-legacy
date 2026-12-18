package pl.training.workshop.m5.s02_push_down.step3;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Raport produktów przeterminowanych. Krok 3: przyjmuje tylko żywność - klient przełączony na podklasę, zanim
 * metoda zejdzie w dół.
 */
public class ExpiryReport {
    public List<String> expiredNames(List<FoodProduct> products, LocalDate today) {
        List<String> names = new ArrayList<>();
        for (FoodProduct product : products) {
            if (product.isExpired(today)) {
                names.add(product.name());
            }
        }
        return names;
    }
}
