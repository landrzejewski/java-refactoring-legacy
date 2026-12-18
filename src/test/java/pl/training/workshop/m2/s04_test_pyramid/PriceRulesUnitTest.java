package pl.training.workshop.m2.s04_test_pyramid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testy jednostkowe reguły ceny (od kroku 2): czyste obliczenie, bez plików. Każdy wskazuje jedną granicę,
 * więc nieudany test od razu mówi, która reguła pękła (slajd 2.4, „Piramida testów”).
 */
abstract class PriceRulesUnitTest {
    protected abstract PriceRules newPriceRules();

    private BigDecimal total(OrderLine... lines) {
        return newPriceRules().total(List.of(lines));
    }

    @Test
    @DisplayName("granica rabatu: 9 sztuk bez rabatu, 10 z rabatem 5%")
    void bulkDiscountFromTenItems() {
        assertEquals(new BigDecimal("405.00"), total(new OrderLine("A-100", 9)));
        assertEquals(new BigDecimal("427.50"), total(new OrderLine("A-100", 10)));
    }

    @Test
    @DisplayName("granica dostawy: 199.98 + 14.99, 200.00 bez dostawy")
    void shippingBelowTwoHundred() {
        assertEquals(new BigDecimal("214.97"), total(new OrderLine("A-100", 4), new OrderLine("C-300", 2)));
        assertEquals(new BigDecimal("200.00"), total(new OrderLine("A-100", 4), new OrderLine("D-400", 4)));
    }

    @Test
    @DisplayName("rabat zaokrąglany do grosza przed dostawą: 10 x 9.99 -> 94.91 + 14.99 = 109.90")
    void discountRoundedBeforeShipping() {
        assertEquals(new BigDecimal("109.90"), total(new OrderLine("C-300", 10)));
    }

    @Test
    @DisplayName("cennik zna A-100, nie zna Z-999")
    void catalog() {
        assertTrue(newPriceRules().knows("A-100"));
        assertFalse(newPriceRules().knows("Z-999"));
    }
}
