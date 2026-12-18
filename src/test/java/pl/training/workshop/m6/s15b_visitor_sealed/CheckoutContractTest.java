package pl.training.workshop.m6.s15b_visitor_sealed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.Sources;

/**
 * Zachowanie kasy zapisane PRZED wprowadzeniem Odwiedzającego. Każdy wariant (start, step1...) daje
 * ten sam podatek, te same linie i ten sam paragon - także wtedy, gdy na końcu Odwiedzający znika
 * na rzecz {@code sealed} i {@code switch}.
 */
abstract class CheckoutContractTest {
    static final CartLine BOOK = CartLine.book("Refaktoryzacja", "89.00");
    static final CartLine COFFEE = CartLine.food("Kawa ziarnista", "12.35");
    static final CartLine GIFT_CARD = CartLine.giftCard("100.00");

    /** Hook wariantu: punkt wejścia danego kroku. */
    protected abstract Checkout newCheckout();

    /** Hook: od którego kroku w kasie nie ma już łańcuchów {@code instanceof} (krok 3 i 4). */
    protected boolean dispatchesWithoutInstanceof() {
        return false;
    }

    /** Hook: od którego kroku hierarchia pozycji jest zapieczętowana (krok 4). */
    protected boolean sealedHierarchy() {
        return false;
    }

    /** Kod źródłowy pliku wariantu bez komentarzy (Javadoc może wspominać o instanceof i default). */
    private String variantCode(String file) {
        Path path = Sources.dirOf(newCheckout().getClass().getPackageName()).resolve(file);
        return Sources.read(path).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
    }

    @Nested
    @DisplayName("podatek od pozycji")
    class Tax {
        @Test
        @DisplayName("książka: stawka obniżona 5%")
        void bookHasReducedRate() {
            assertEquals(new BigDecimal("4.45"), newCheckout().tax(BOOK));
        }

        /** Łapie: inne zaokrąglenie przy przenoszeniu reguły (HALF_EVEN dałoby 0.50). */
        @Test
        @DisplayName("zaokrąglenie HALF_UP: 10.10 × 5% = 0.505 -> 0.51")
        void roundsHalfUp() {
            assertEquals(new BigDecimal("0.51"), newCheckout().tax(CartLine.book("Wiedźmin", "10.10")));
        }

        @Test
        @DisplayName("żywność: stawka 8%")
        void foodRate() {
            assertEquals(new BigDecimal("0.99"), newCheckout().tax(COFFEE));
        }

        /**
         * Łapie: „ujednolicenie” wyniku do {@code new BigDecimal("0.00")} albo {@code ZERO.setScale(2)}.
         * {@code equals} w {@code BigDecimal} porównuje też skalę, a skala trafia na paragon („W TYM VAT: 0”).
         */
        @Test
        @DisplayName("karta podarunkowa: dokładnie BigDecimal.ZERO (skala 0), jak w start")
        void giftCardTaxIsExactlyZero() {
            assertEquals(BigDecimal.ZERO, newCheckout().tax(GIFT_CARD));
        }
    }

    @Nested
    @DisplayName("linia paragonu")
    class ReceiptLine {
        @Test
        @DisplayName("książka")
        void bookLine() {
            assertEquals("KSIĄŻKA Refaktoryzacja 89.00 (VAT 5%: 4.45)", newCheckout().receiptLine(BOOK));
        }

        @Test
        @DisplayName("żywność")
        void foodLine() {
            assertEquals("SPOŻYWCZE Kawa ziarnista 12.35 (VAT 8%: 0.99)", newCheckout().receiptLine(COFFEE));
        }

        @Test
        @DisplayName("karta podarunkowa")
        void giftCardLine() {
            assertEquals("KARTA PODARUNKOWA 100.00 (bez VAT)", newCheckout().receiptLine(GIFT_CARD));
        }
    }

    @Nested
    @DisplayName("paragon")
    class Receipt {
        @Test
        @DisplayName("koszyk mieszany: wynik wzorcowy (golden master)")
        void mixedCartReceipt() {
            String receipt = newCheckout().receipt(List.of(GIFT_CARD, BOOK, COFFEE, CartLine.book("Wiedźmin", "10.10")));
            Approvals.verify("m6-s15b-receipt.txt", receipt);
        }

        @Test
        @DisplayName("suma koszyka mieszanego: netto + VAT")
        void mixedCartTotal() {
            String receipt = newCheckout().receipt(List.of(BOOK, COFFEE, GIFT_CARD));
            assertTrue(receipt.endsWith("RAZEM: 206.79\nW TYM VAT: 5.44"), receipt);
        }

        @Test
        @DisplayName("same karty podarunkowe: suma VAT ze skalą 0 („W TYM VAT: 0”)")
        void onlyGiftCardsKeepZeroScale() {
            assertEquals("KARTA PODARUNKOWA 100.00 (bez VAT)\nRAZEM: 100.00\nW TYM VAT: 0",
                    newCheckout().receipt(List.of(GIFT_CARD)));
        }

        @Test
        @DisplayName("pusty koszyk")
        void emptyCart() {
            assertEquals("RAZEM: 0\nW TYM VAT: 0", newCheckout().receipt(List.of()));
        }
    }

    @Nested
    @DisplayName("struktura wariantu")
    class Structure {
        /** Łapie: krok 3 „zakończony”, choć jedna operacja nadal sprawdza klasę pozycji. */
        @Test
        @DisplayName("kasa nie sprawdza klasy pozycji przez instanceof (od kroku 3)")
        void noInstanceofChains() {
            assumeTrue(dispatchesWithoutInstanceof(), "wariant jeszcze ma łańcuchy instanceof");
            assertFalse(variantCode("ReceiptService.java").contains("instanceof"));
        }

        /**
         * Łapie: {@code default} w {@code switch} po zapieczętowanej hierarchii. Kod się kompiluje, ale nowa
         * klasa pozycji trafiłaby po cichu do gałęzi domyślnej - znika kontrola, dla której był Odwiedzający.
         */
        @Test
        @DisplayName("hierarchia sealed i switch bez default (krok 4)")
        void sealedAndExhaustive() {
            assumeTrue(sealedHierarchy(), "wariant nie ma jeszcze hierarchii sealed");
            assertTrue(variantCode("Item.java").contains("sealed interface Item permits"));
            assertFalse(variantCode("ReceiptService.java").contains("default"));
        }
    }
}
