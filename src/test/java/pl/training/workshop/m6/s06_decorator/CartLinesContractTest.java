package pl.training.workshop.m6.s06_decorator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Cena i opis pozycji dla wszystkich 2³ = 8 kombinacji dodatków oraz praca stacji pakowania.
 * Dodatki w starym kodzie: pakowanie +9.99, potem ubezpieczenie 2% (zaokrąglone do grosza) od ceny
 * z pakowaniem, potem ekspres +15.00. Każdy wariant sceny dziedziczy te same testy.
 */
abstract class CartLinesContractTest {
    private static final Product MUG = new Product("MUG-1", "Kubek", new BigDecimal("49.90"));
    private static final Product BOOK = new Product("BOOK-1", "Książka", new BigDecimal("34.50"));
    private static final Product CARD = new Product("CARD-1", "Kartka", new BigDecimal("6.00"));

    /** Hook wariantu: jak utworzyć koszyk w danym kroku. */
    protected abstract CartLines newCart();

    @Nested
    @DisplayName("cena i opis")
    class PriceAndDescription {
        @ParameterizedTest(name = "pakowanie={0}, ubezpieczenie={1}, ekspres={2}: {3}, {4}")
        @CsvSource(delimiter = '|', textBlock = """
                false | false | false | 49.90 | Kubek
                true  | false | false | 59.89 | Kubek + pakowanie
                false | true  | false | 50.90 | Kubek + ubezpieczenie
                false | false | true  | 64.90 | Kubek + ekspres
                true  | true  | false | 61.09 | Kubek + pakowanie + ubezpieczenie
                true  | false | true  | 74.89 | Kubek + pakowanie + ekspres
                false | true  | true  | 65.90 | Kubek + ubezpieczenie + ekspres
                true  | true  | true  | 76.09 | Kubek + pakowanie + ubezpieczenie + ekspres
                """)
        @DisplayName("osiem kombinacji dodatków")
        void allCombinations(boolean giftWrap, boolean insured, boolean express, String price, String description) {
            CartLines cart = newCart();
            cart.add(new LineRequest(MUG, giftWrap, insured, express));
            assertEquals(List.of(new BigDecimal(price)), cart.prices());
            assertEquals(List.of(description), cart.descriptions());
        }

        /**
         * Kolejność warstw należy do zachowania. Łapie odwrotne zagnieżdżenie
         * ({@code GiftWrapped(Insured(...))}) i przeniesienie pakowania do dekoratora jako pierwszego, gdy
         * ubezpieczenie jest jeszcze flagą w pozycji: wtedy ubezpieczenie liczy się od ceny bez pakowania (60.89).
         */
        @Test
        @DisplayName("ubezpieczenie liczy 2% od ceny razem z pakowaniem: 49.90 + 9.99 + 1.20")
        void insuranceIncludesGiftWrap() {
            CartLines cart = newCart();
            cart.add(new LineRequest(MUG, true, true, false));
            assertEquals(List.of(new BigDecimal("61.09")), cart.prices());
        }
    }

    @Nested
    @DisplayName("stacja pakowania")
    class Packing {
        /**
         * Łapie stację pakowania, która rozpoznaje pakowanie po klasie ({@code instanceof GiftWrapped},
         * {@code instanceof LineItem}): po opakowaniu w Insured albo Express obiekt ma inną klasę.
         */
        @Test
        @DisplayName("znajduje pozycje do pakowania także pod ubezpieczeniem i ekspresem")
        void findsWrappedItemsUnderOtherLayers() {
            CartLines cart = newCart();
            cart.add(new LineRequest(MUG, true, true, false));
            cart.add(new LineRequest(BOOK, false, true, true));
            cart.add(new LineRequest(CARD, true, false, true));
            cart.add(new LineRequest(BOOK, true, false, false));
            assertEquals(List.of("MUG-1", "CARD-1", "BOOK-1"), cart.toWrap());
        }

        @Test
        @DisplayName("pozycje bez pakowania nie trafiają na stację")
        void skipsItemsWithoutGiftWrap() {
            CartLines cart = newCart();
            cart.add(new LineRequest(BOOK, false, true, true));
            assertEquals(List.of(), cart.toWrap());
        }
    }
}
