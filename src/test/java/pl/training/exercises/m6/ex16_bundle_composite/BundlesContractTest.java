package pl.training.exercises.m6.ex16_bundle_composite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie zestawów zapisane przed wyodrębnieniem Kompozytu. Wspólne dla start (Twój kod) i solution.
 * Najważniejsze są różnice w zarządzaniu składnikami: powtórzenia i widok vs kopia.
 */
abstract class BundlesContractTest {
    static final Product PHONE = Product.of("PHONE-1", "1299.99");
    static final Product CASE = Product.of("CASE-1", "50.00");
    static final Product CABLE = Product.of("CABLE-1", "19.90");
    static final Product MUG = Product.of("MUG-1", "24.50");

    protected abstract CartItem bundle(String name);

    protected abstract void addToBundle(CartItem bundle, CartItem item);

    protected abstract List<CartItem> bundleComponents(CartItem bundle);

    protected abstract CartItem giftSet(String name);

    protected abstract void addToGiftSet(CartItem giftSet, CartItem item);

    protected abstract List<CartItem> giftSetContents(CartItem giftSet);

    private CartItem bundleOf(CartItem... items) {
        CartItem bundle = bundle("startowy");
        for (CartItem item : items) {
            addToBundle(bundle, item);
        }
        return bundle;
    }

    private CartItem giftSetOf(CartItem... items) {
        CartItem giftSet = giftSet("dla-taty");
        for (CartItem item : items) {
            addToGiftSet(giftSet, item);
        }
        return giftSet;
    }

    @Nested
    @DisplayName("ceny")
    class Prices {
        @Test
        @DisplayName("zestaw: suma składników minus 10%, zaokrąglenie HALF_UP")
        void bundleDiscount() {
            assertEquals(new BigDecimal("1232.90"), bundleOf(PHONE, CASE, CABLE).price());
        }

        @Test
        @DisplayName("pusty zestaw kosztuje 0.00")
        void emptyBundle() {
            assertEquals(new BigDecimal("0.00"), bundleOf().price());
        }

        @Test
        @DisplayName("zestaw prezentowy: suma plus 9.90 za pakowanie")
        void giftSetAddsWrapping() {
            assertEquals(new BigDecimal("54.30"), giftSetOf(CABLE, MUG).price());
        }

        /** Łapie: wspólne {@code price()} w nadklasie, które „ujednolica” pusty zestaw do zera. */
        @Test
        @DisplayName("pusty zestaw prezentowy kosztuje samo pakowanie (zachowanie zastane)")
        void emptyGiftSetCostsWrapping() {
            assertEquals(new BigDecimal("9.90"), giftSetOf().price());
        }

        @Test
        @DisplayName("zestaw w zestawie prezentowym: kompozyty się zagnieżdżają")
        void bundleInsideGiftSet() {
            assertEquals(new BigDecimal("67.77"), giftSetOf(bundleOf(CABLE, MUG, CABLE)).price());
        }

        @Test
        @DisplayName("SKU zestawu i zestawu prezentowego: prefiks rodzaju i nazwa")
        void skus() {
            assertEquals("BUNDLE:startowy", bundle("startowy").sku());
            assertEquals("GIFT:dla-taty", giftSet("dla-taty").sku());
        }
    }

    @Nested
    @DisplayName("zarządzanie składnikami")
    class Management {
        @Test
        @DisplayName("zestaw przyjmuje powtórzenia: dwa kable to dwie pozycje")
        void bundleKeepsDuplicates() {
            assertEquals(2, bundleComponents(bundleOf(CABLE, CABLE)).size());
        }

        /** Łapie: przeniesienie {@code add} zestawu do nadklasy bez nadpisania w zestawie prezentowym. */
        @Test
        @DisplayName("zestaw prezentowy pomija ten sam SKU dodany drugi raz")
        void giftSetSkipsDuplicateSku() {
            CartItem giftSet = giftSetOf(MUG, MUG);
            assertEquals(1, giftSetContents(giftSet).size());
            assertEquals(new BigDecimal("34.40"), giftSet.price());
        }

        /**
         * Łapie: nadpisane {@code add} w zestawie prezentowym, które przed {@code super.add} porównuje
         * {@code item.sku()} ze składnikami - dla {@code null} rzuca NPE bez komunikatu „item”. Zestaw prezentowy
         * ma już składnik, bo przy pustej liście porównanie w ogóle by się nie wykonało.
         */
        @Test
        @DisplayName("oba odrzucają null z komunikatem „item”")
        void bothRejectNull() {
            assertEquals("item", assertThrows(NullPointerException.class, () -> addToBundle(bundleOf(), null)).getMessage());
            assertEquals("item", assertThrows(NullPointerException.class, () -> addToGiftSet(giftSetOf(MUG), null)).getMessage());
        }

        @Test
        @DisplayName("zestaw zwraca kopię: późniejsze dodanie jej nie zmienia")
        void bundleComponentsAreSnapshot() {
            CartItem bundle = bundleOf(PHONE);
            List<CartItem> snapshot = bundleComponents(bundle);
            addToBundle(bundle, CASE);
            assertEquals(List.of(PHONE), snapshot);
        }

        /** Łapie: ujednolicenie getterów do {@code List.copyOf} - widok zestawu prezentowego przestałby nadążać. */
        @Test
        @DisplayName("zestaw prezentowy zwraca widok: widzi późniejsze dodanie, ale nie pozwala zapisać")
        void giftSetContentsIsLiveReadOnlyView() {
            CartItem giftSet = giftSetOf(MUG);
            List<CartItem> view = giftSetContents(giftSet);
            addToGiftSet(giftSet, CABLE);
            assertEquals(List.of(MUG, CABLE), view);
            assertThrows(UnsupportedOperationException.class, () -> view.add(PHONE));
        }
    }
}
