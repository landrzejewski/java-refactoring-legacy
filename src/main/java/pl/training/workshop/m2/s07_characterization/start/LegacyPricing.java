package pl.training.workshop.m2.s07_characterization.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import pl.training.workshop.m2.s07_characterization.Item;
import pl.training.workshop.m2.s07_characterization.PriceCalculation;

/**
 * Stary cennik bez specyfikacji. Jedynym wiarygodnym źródłem wiedzy o jego zachowaniu jest kod
 * (slajd 2.7, „Test charakteryzujący”). Regulamin mówi o rabacie hurtowym od 10 sztuk - kod daje go od 11.
 */
public class LegacyPricing implements PriceCalculation {
    private static final Map<String, BigDecimal> PRICES = Map.of(
            "A-100", new BigDecimal("45.00"),
            "B-200", new BigDecimal("120.00"),
            "C-300", new BigDecimal("9.99"));

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LegacyPricing() {
    }

    @Override
    public BigDecimal total(Item... items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Item i : items) {
            BigDecimal p = PRICES.get(i.sku());
            if (p == null) {
                throw new IllegalArgumentException("unknown sku " + i.sku());
            }
            BigDecimal line = p.multiply(BigDecimal.valueOf(i.quantity()));
            if (i.quantity() > 10) {
                line = line.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
            }
            sum = sum.add(line);
        }
        return sum;
    }
}
