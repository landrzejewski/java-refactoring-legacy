package pl.training.exercises.m6.ex03_pizzeria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static pl.training.exercises.m6.ex03_pizzeria.Extra.DOUBLE_CHEESE;
import static pl.training.exercises.m6.ex03_pizzeria.Extra.GLUTEN_FREE;
import static pl.training.exercises.m6.ex03_pizzeria.Extra.JALAPENO;
import static pl.training.exercises.m6.ex03_pizzeria.Extra.STUFFED_CRUST;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Wycena i opis pizzy. Te same testy uruchamia {@link PizzeriaTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link Pizzeria}, {@link PizzaOrder}, {@link Extra} i {@link Receipt}.
 */
abstract class PizzeriaContract {

    protected abstract Pizzeria pizzeria();

    private Receipt order(String menuItem, String size, Extra... extras) {
        return pizzeria().order(new PizzaOrder(menuItem, size, List.of(extras)));
    }

    @ParameterizedTest(name = "{0} {1} -> {2}, {3} zl")
    @CsvSource({
            "MARGHERITA,    S, Margherita 26 cm,    24.00",
            "MARGHERITA,    M, Margherita 32 cm,    29.00",
            "MARGHERITA,    L, Margherita 40 cm,    37.00",
            "DIAVOLA,       M, Diavola 32 cm,       34.00",
            "CAPRICCIOSA,   M, Capricciosa 32 cm,   33.00",
            "WEGETARIANSKA, S, Wegetarianska 26 cm, 26.50",
            "WEGETARIANSKA, L, Wegetarianska 40 cm, 39.50"})
    void menuPizzaWithoutExtras(String menuItem, String size, String description, String price) {
        assertReceipt(description, price, order(menuItem, size));
    }

    @ParameterizedTest(name = "{0} {1} + {2} -> {4} zl")
    @CsvSource({
            "MARGHERITA,    S, DOUBLE_CHEESE, 'Margherita 26 cm, podwojny ser',            28.00",
            "MARGHERITA,    M, DOUBLE_CHEESE, 'Margherita 32 cm, podwojny ser',            33.00",
            "MARGHERITA,    L, DOUBLE_CHEESE, 'Margherita 40 cm, podwojny ser',            43.00",
            "MARGHERITA,    M, JALAPENO,      'Margherita 32 cm, jalapeno',                32.00",
            "MARGHERITA,    M, GLUTEN_FREE,   'Margherita 32 cm, ciasto bezglutenowe',     33.35",
            "MARGHERITA,    L, GLUTEN_FREE,   'Margherita 40 cm, ciasto bezglutenowe',     42.55",
            "WEGETARIANSKA, M, GLUTEN_FREE,   'Wegetarianska 32 cm, ciasto bezglutenowe',  36.23",
            "MARGHERITA,    L, STUFFED_CRUST, 'Margherita 40 cm, brzeg z serem',           44.00"})
    void eachExtraHasItsPriceAndDescription(String menuItem, String size, Extra extra, String description, String price) {
        assertReceipt(description, price, order(menuItem, size, extra));
    }

    @Test
    void glutenFreeSurchargeIsCountedFromPizzaWithoutOtherExtras() {
        assertReceipt("Margherita 32 cm, ciasto bezglutenowe, podwojny ser, jalapeno", "40.35",
                order("MARGHERITA", "M", JALAPENO, DOUBLE_CHEESE, GLUTEN_FREE));
    }

    @Test
    void allExtrasTogether() {
        assertReceipt("Capricciosa 40 cm, ciasto bezglutenowe, brzeg z serem, podwojny ser, jalapeno", "63.15",
                order("CAPRICCIOSA", "L", DOUBLE_CHEESE, GLUTEN_FREE, JALAPENO, STUFFED_CRUST));
    }

    /** Kolejność dodatków w opisie jest stała: ciasto, brzeg, ser, jalapeno. Nie zależy od kolejności w zamówieniu. */
    @ParameterizedTest(name = "{0}, {1}, {2}, {3}")
    @CsvSource({
            "DOUBLE_CHEESE, GLUTEN_FREE,   JALAPENO,      STUFFED_CRUST",
            "STUFFED_CRUST, JALAPENO,      GLUTEN_FREE,   DOUBLE_CHEESE",
            "JALAPENO,      DOUBLE_CHEESE, STUFFED_CRUST, GLUTEN_FREE",
            "GLUTEN_FREE,   STUFFED_CRUST, DOUBLE_CHEESE, JALAPENO"})
    void orderOfExtrasInRequestDoesNotMatter(Extra first, Extra second, Extra third, Extra fourth) {
        assertReceipt("Diavola 40 cm, ciasto bezglutenowe, brzeg z serem, podwojny ser, jalapeno", "64.30",
                order("DIAVOLA", "L", first, second, third, fourth));
    }

    @Test
    void repeatedExtraCountsOnce() {
        assertReceipt("Margherita 32 cm, ciasto bezglutenowe, jalapeno", "36.35",
                order("MARGHERITA", "M", JALAPENO, GLUTEN_FREE, JALAPENO, GLUTEN_FREE));
    }

    @ParameterizedTest(name = "rozmiar {0}")
    @CsvSource({"S", "M"})
    void stuffedCrustOnlyForLarge(String size) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> order("MARGHERITA", size, DOUBLE_CHEESE, STUFFED_CRUST));
        assertEquals("Brzeg z serem tylko dla rozmiaru L", error.getMessage());
    }

    @ParameterizedTest(name = "rozmiar \"{0}\"")
    @CsvSource({"XL", "m", "''"})
    void unknownSizeIsRejected(String size) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> order("MARGHERITA", size));
        assertEquals("Nieznany rozmiar: " + size, error.getMessage());
    }

    @Test
    void unknownSizeIsReportedBeforeStuffedCrust() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> order("MARGHERITA", "XL", STUFFED_CRUST));
        assertEquals("Nieznany rozmiar: XL", error.getMessage());
    }

    @ParameterizedTest(name = "pozycja \"{0}\"")
    @CsvSource({"HAWAJSKA", "margherita"})
    void unknownMenuItemIsRejectedBeforeSize(String menuItem) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> order(menuItem, "XL"));
        assertEquals("Nie ma w menu: " + menuItem, error.getMessage());
    }

    @Test
    void lunchOffer() {
        List<Receipt> offer = pizzeria().lunchOffer();

        assertEquals(List.of(
                "Margherita 32 cm [lunch -25%]",
                "Diavola 32 cm, jalapeno [lunch -25%]",
                "Wegetarianska 32 cm, ciasto bezglutenowe [lunch -25%]"),
                offer.stream().map(Receipt::description).toList());
        assertPrice("21.75", offer.get(0).price());
        assertPrice("27.75", offer.get(1).price());
        assertPrice("27.17", offer.get(2).price());
    }

    @Test
    void lunchDiscountCoversExtrasAndIsRoundedHalfUp() {
        Receipt regular = order("WEGETARIANSKA", "M", GLUTEN_FREE);
        Receipt lunch = pizzeria().lunchOffer().get(2);

        assertPrice("36.23", regular.price());
        assertEquals(regular.description() + " [lunch -25%]", lunch.description());
        assertPrice("27.17", lunch.price());
    }

    private static void assertReceipt(String description, String price, Receipt receipt) {
        assertEquals(description, receipt.description());
        assertPrice(price, receipt.price());
    }

    private static void assertPrice(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "oczekiwano " + expected + " zl, jest " + actual);
    }
}
