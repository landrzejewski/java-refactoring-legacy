package pl.training.workshop.m7.s04_remove_duplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Krok 1 ze slajdu 7.4: każda kopia reguły rabatu ilościowego opisana osobno, z obecnymi wynikami,
 * granicą ilości i zaokrągleniem. Wyniki są przypięte per kanał - także te, które wyglądają na błąd.
 *
 * <pre>
 * | koszyk                         | web (start)  | web (od kroku 2) | mobile | b2b    |
 * | 9 x 20,00                      | 180,00       | 180,00           | 180,00 | 182,00 |
 * | 10 x 20,00                     | 190,00       | 190,00           | 190,00 | 192,00 |
 * | 10 x 1,01 (rabat 0,505)        | 9,59         | 9,59             | 9,60   | 11,59  |
 * | 7 x 9,90 + 3 x 10,20 (99,90)   | 94,91        | 94,90            | 94,90  | 96,90  |
 * </pre>
 */
abstract class VolumeDiscountContractTest {
    private static final List<CartLine> NINE_PIECES = List.of(line("CABLE-1", "20.00", 9));
    private static final List<CartLine> TEN_PIECES = List.of(line("CABLE-1", "20.00", 10));
    /** 5% z 10,10 to 0,505 - zaokrąglenie wypada dokładnie na pół grosza. */
    private static final List<CartLine> HALF_PENNY = List.of(line("CABLE-1", "1.01", 10));
    /** 99,90 zł, które w {@code double} sumuje się do 99,89999... - 5% rabatu spada z 5,00 na 4,99. */
    private static final List<CartLine> DOUBLE_SUM = List.of(line("CABLE-1", "9.90", 7), line("MUG-1", "10.20", 3));

    protected abstract Checkout web();

    protected abstract Checkout mobile();

    protected abstract Checkout b2b();

    /** Hook zmiany zachowania: od kroku 2 sklep internetowy liczy na {@code BigDecimal} zamiast {@code double}. */
    protected boolean webComputesExactly() {
        return false;
    }

    private static CartLine line(String sku, String price, int quantity) {
        return new CartLine(sku, new BigDecimal(price), quantity);
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(new BigDecimal(expected), actual);
    }

    /** Dla podklas kroków ze wspólną regułą: żadnej flagi „dla zgodności” w sygnaturach (slajd 7.4). */
    protected static void assertNoBooleanParameter(String className) throws ClassNotFoundException {
        Class<?> rule = Class.forName(className);
        for (Method method : rule.getDeclaredMethods()) {
            assertTrue(Arrays.stream(method.getParameterTypes())
                            .noneMatch(type -> type == boolean.class || type == Boolean.class),
                    () -> "parametr logiczny w " + method + " utrwala przypadkową różnicę jako regułę");
        }
    }

    @Nested
    @DisplayName("sklep internetowy")
    class Web {
        @Test
        @DisplayName("9 sztuk - bez rabatu")
        void ninePiecesNoDiscount() {
            assertAmount("180.00", web().total(NINE_PIECES));
        }

        @Test
        @DisplayName("10 sztuk - rabat 5%")
        void tenPiecesDiscount() {
            assertAmount("190.00", web().total(TEN_PIECES));
        }

        @Test
        @DisplayName("pół grosza rabatu zaokrąglone w górę (HALF_UP)")
        void halfPennyRoundsUp() {
            assertAmount("9.59", web().total(HALF_PENNY));
        }

        @Test
        @DisplayName("koszyk 99,90 zł: double daje 94,91, BigDecimal 94,90 (zmiana zachowania w kroku 2)")
        void doubleSumDiffersByOnePenny() {
            assertAmount(webComputesExactly() ? "94.90" : "94.91", web().total(DOUBLE_SUM));
        }

        @Test
        @DisplayName("pusty koszyk kosztuje 0,00")
        void emptyCart() {
            assertAmount("0.00", web().total(List.of()));
        }
    }

    @Nested
    @DisplayName("aplikacja mobilna")
    class Mobile {
        @Test
        @DisplayName("9 sztuk - bez rabatu")
        void ninePiecesNoDiscount() {
            assertAmount("180.00", mobile().total(NINE_PIECES));
        }

        @Test
        @DisplayName("10 sztuk - rabat 5%")
        void tenPiecesDiscount() {
            assertAmount("190.00", mobile().total(TEN_PIECES));
        }

        @Test
        @DisplayName("pół grosza rabatu zaokrąglone do parzystej (HALF_EVEN) - przypięte, decyduje właściciel reguły")
        void halfPennyRoundsHalfEven() {
            assertAmount("9.60", mobile().total(HALF_PENNY));
        }

        @Test
        @DisplayName("koszyk 99,90 zł - 94,90")
        void exactSum() {
            assertAmount("94.90", mobile().total(DOUBLE_SUM));
        }
    }

    @Nested
    @DisplayName("oferta B2B")
    class B2B {
        @Test
        @DisplayName("9 sztuk - bez rabatu, z opłatą kanału 2,00")
        void ninePiecesNoDiscountButFee() {
            assertAmount("182.00", b2b().total(NINE_PIECES));
        }

        @Test
        @DisplayName("10 sztuk - rabat liczony bez opłaty, opłata doliczona po rabacie")
        void feeAddedAfterDiscount() {
            assertAmount("192.00", b2b().total(TEN_PIECES));
        }

        @Test
        @DisplayName("pół grosza rabatu zaokrąglone w górę, potem opłata")
        void halfPennyRoundsUpThenFee() {
            assertAmount("11.59", b2b().total(HALF_PENNY));
        }

        @Test
        @DisplayName("koszyk 99,90 zł - 96,90")
        void exactSumWithFee() {
            assertAmount("96.90", b2b().total(DOUBLE_SUM));
        }

        @Test
        @DisplayName("pusty koszyk - sama opłata kanału")
        void emptyCartOnlyFee() {
            assertAmount("2.00", b2b().total(List.of()));
        }
    }
}
