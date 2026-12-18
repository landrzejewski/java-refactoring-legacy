package pl.training.workshop.m2.s07_characterization.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import pl.training.workshop.m2.s07_characterization.Item;
import pl.training.workshop.m2.s07_characterization.PriceCalculation;

/**
 * Nowa implementacja cennika, napisana na podstawie testów charakteryzujących, a nie regulaminu.
 * Zachowuje WSZYSTKIE ustalone osobliwości: rabat od 11 sztuk (nie od 10), rabat liczony na pozycję,
 * zaokrąglenie tylko pozycji z rabatem, wynik {@code 0} (bez skali) dla pustej listy, ujemne ilości bez
 * walidacji. Równoważność ze {@link LegacyPricing} sprawdza test na literałach i na danych losowych z ziarnem.
 */
public class Pricing implements PriceCalculation {
    static final Map<String, BigDecimal> CATALOG = Map.of(
            "A-100", new BigDecimal("45.00"),
            "B-200", new BigDecimal("120.00"),
            "C-300", new BigDecimal("9.99"));
    /** ZNANA ROZBIEŻNOŚĆ: regulamin mówi o rabacie od 10 sztuk. Zmiana wymaga decyzji właściciela cennika. */
    static final int BULK_DISCOUNT_ABOVE = 10;
    static final BigDecimal BULK_FACTOR = new BigDecimal("0.95");

    @Override
    public BigDecimal total(Item... items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Item item : items) {
            sum = sum.add(lineTotal(item));
        }
        return sum;
    }

    private static BigDecimal lineTotal(Item item) {
        BigDecimal line = unitPrice(item.sku()).multiply(BigDecimal.valueOf(item.quantity()));
        return item.quantity() > BULK_DISCOUNT_ABOVE
                ? line.multiply(BULK_FACTOR).setScale(2, RoundingMode.HALF_UP)
                : line;
    }

    private static BigDecimal unitPrice(String sku) {
        BigDecimal price = CATALOG.get(sku);
        if (price == null) {
            throw new IllegalArgumentException("unknown sku " + sku);
        }
        return price;
    }
}
