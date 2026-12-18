package pl.training.workshop.m6.s13_one_many;

import java.math.BigDecimal;

/**
 * Kryteria z formularza wyszukiwarki. {@code null} w polu oznacza „dowolne”.
 * Formularz bez żadnego kryterium daje pustą listę specyfikacji.
 */
public record SearchCriteria(String color, BigDecimal maxPrice, boolean onlyAvailable) {
    public static SearchCriteria none() {
        return new SearchCriteria(null, null, false);
    }
}
