package pl.training.workshop.m4.s10_named_constants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Wycena koszyka zapisana przed nadaniem nazw literałom (slajdy 4.10). Dwie reguły z tą samą wartością 10
 * mają osobne testy granic: limit liczy POZYCJE ({@code > 10} odrzuca), rabat liczy SZTUKI ({@code >= 10}).
 * Kwoty porównujemy przez {@code equals}, czyli razem ze skalą.
 */
abstract class CartPricingContractTest {
    private static final BigDecimal PRICE = new BigDecimal("19.99");

    protected abstract CartPricing newCartService();

    private static List<CartItem> lines(int lines) {
        List<CartItem> items = new ArrayList<>();
        for (int i = 1; i <= lines; i++) {
            items.add(new CartItem("SKU-" + i, 1, PRICE));
        }
        return items;
    }

    private CartQuote quotePieces(int pieces) {
        return newCartService().quote("NEW", List.of(new CartItem("KAWA", pieces, PRICE)));
    }

    @Nested
    @DisplayName("rabat hurtowy: od 10 sztuk")
    class Wholesale {
        @Test
        @DisplayName("9 sztuk: bez rabatu")
        void nineItemsNoDiscount() {
            assertEquals(new CartQuote(new BigDecimal("179.91"), ""), quotePieces(9));
        }

        /**
         * Łapie stałą utworzoną z liczby zmiennoprzecinkowej, {@code new BigDecimal(0.95)}: 199.90 x 0.9499999...
         * po zaokrągleniu daje 189.90 zamiast 189.91. Łapie też {@code >} zamiast {@code >=}.
         */
        @Test
        @DisplayName("10 sztuk: rabat 5%, dokładnie 189.91 ze skalą 2")
        void tenItemsGetExactDiscount() {
            assertEquals(new CartQuote(new BigDecimal("189.91"), "rabat hurtowy 5%"), quotePieces(10));
        }

        @Test
        @DisplayName("11 sztuk: rabat 5%")
        void elevenItemsGetDiscount() {
            assertEquals(new BigDecimal("208.90"), quotePieces(11).total());
        }
    }

    @Nested
    @DisplayName("limit koszyka: najwyżej 10 pozycji")
    class CartLimit {
        @Test
        @DisplayName("9 pozycji: wycena bez rabatu")
        void nineLines() {
            assertEquals(new BigDecimal("179.91"), newCartService().quote("NEW", lines(9)).total());
        }

        /** Łapie wspólną stałą z warunkiem {@code >=} skopiowanym z reguły rabatu. */
        @Test
        @DisplayName("10 pozycji: jeszcze dozwolone (i to już 10 sztuk, więc z rabatem)")
        void tenLinesAreAllowed() {
            assertEquals(new BigDecimal("189.91"), newCartService().quote("NEW", lines(10)).total());
        }

        @Test
        @DisplayName("11 pozycji: odrzucone z dokładnym komunikatem")
        void elevenLinesAreRejected() {
            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> newCartService().quote("NEW", lines(11)));
            assertEquals("koszyk może mieć najwyżej 10 pozycji", error.getMessage());
        }
    }

    @Nested
    @DisplayName("statusy koszyka")
    class Statuses {
        @Test
        @DisplayName("PAID: ceny zamrożone")
        void paidCartIsFrozen() {
            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> newCartService().quote("PAID", lines(1)));
            assertEquals("koszyk jest opłacony, ceny są zamrożone", error.getMessage());
        }

        /**
         * Status spoza listy (tu {@code "new"} małymi literami) jest odrzucany z nazwą w komunikacie: stałe
         * typu {@code String} nie chronią przed złą wartością z zewnątrz. Literówkę w samej stałej (np.
         * {@code STATUS_NEW = "New"}) kompilator przepuści, a łapią ją pozostałe testy, które wyceniają
         * koszyk w statusie {@code "NEW"} albo {@code "PAID"}.
         */
        @Test
        @DisplayName("nieznany status: błąd z nazwą statusu")
        void unknownStatusIsRejected() {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> newCartService().quote("new", lines(1)));
            assertEquals("nieznany status koszyka: new", error.getMessage());
        }
    }
}
