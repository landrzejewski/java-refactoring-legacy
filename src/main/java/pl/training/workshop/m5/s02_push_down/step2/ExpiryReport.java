package pl.training.workshop.m5.s02_push_down.step2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Raport produktów przeterminowanych. Przegląda cały katalog, bo {@code isExpired} ma każdy produkt. */
public class ExpiryReport {
    public List<String> expiredNames(List<Product> products, LocalDate today) {
        List<String> names = new ArrayList<>();
        for (Product product : products) {
            if (product.isExpired(today)) {
                names.add(product.name());
            }
        }
        return names;
    }
}
