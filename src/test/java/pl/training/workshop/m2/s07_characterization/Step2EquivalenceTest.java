package pl.training.workshop.m2.s07_characterization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static pl.training.workshop.m2.s07_characterization.Item.item;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m2.s07_characterization.step2.LegacyPricing;
import pl.training.workshop.m2.s07_characterization.step2.Pricing;

/**
 * Test równoważności starej i nowej implementacji cennika (slajd 2.7). Dwie części:
 * <ul>
 *   <li>wartości LITERALNE ustalone na starej wersji i przejrzane przez człowieka - sprawdzane na obu
 *       implementacjach; błąd wspólny dla obu wersji nie przejdzie niezauważony, a literały zostają po
 *       usunięciu {@code LegacyPricing};</li>
 *   <li>porównanie na danych losowych z ustalonym ziarnem - duża przestrzeń wejść, a test nadal powtarzalny.</li>
 * </ul>
 */
@DisplayName("m2/s07 step2 - równoważność LegacyPricing i Pricing")
final class Step2EquivalenceTest {
    private static final long SEED = 20260302L;
    private static final List<String> SKUS = List.of("A-100", "B-200", "C-300");

    private final PriceCalculation legacy = new LegacyPricing();
    private final PriceCalculation modern = new Pricing();

    record Literal(Item[] items, String expected) {
    }

    private static final List<Literal> LITERALS = List.of(
            new Literal(new Item[] {item("A-100", 10)}, "450.00"),
            new Literal(new Item[] {item("A-100", 11)}, "470.25"),
            new Literal(new Item[] {item("C-300", 11)}, "104.40"),
            new Literal(new Item[] {item("A-100", 6), item("B-200", 6)}, "990.00"),
            new Literal(new Item[] {}, "0"),
            new Literal(new Item[] {item("A-100", -2)}, "-90.00"));

    @Test
    @DisplayName("obie implementacje dają literalne wartości ustalone na starej wersji")
    void bothMatchLiterals() {
        for (Literal literal : LITERALS) {
            assertEquals(new BigDecimal(literal.expected()), legacy.total(literal.items()), "LegacyPricing");
            assertEquals(new BigDecimal(literal.expected()), modern.total(literal.items()), "Pricing");
        }
    }

    @Test
    @DisplayName("10 000 losowych zamówień (ziarno 20260302): ten sam wynik co do skali")
    void sameResultOnRandomOrdersWithFixedSeed() {
        Random random = new Random(SEED);
        for (int n = 0; n < 10_000; n++) {
            Item[] items = new Item[random.nextInt(5)];
            for (int i = 0; i < items.length; i++) {
                items[i] = item(SKUS.get(random.nextInt(SKUS.size())), random.nextInt(31) - 3);
            }
            assertEquals(legacy.total(items), modern.total(items), () -> "różnica dla " + List.of(items));
        }
    }
}
