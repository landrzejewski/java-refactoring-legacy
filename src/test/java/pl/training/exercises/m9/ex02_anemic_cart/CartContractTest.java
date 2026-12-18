package pl.training.exercises.m9.ex02_anemic_cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Reguła koszyka: maksymalnie 10 sztuk jednego produktu, pozycje tego samego produktu łączone.
 *
 * <p>Rozwiązanie świadomie zmienia zachowanie listy życzeń i kolekcji pozycji, więc test rozgałęzia
 * oczekiwania przez hooki {@link #wishlistEnforcesRules()} i {@link #itemsAreReadOnly()}.
 */
abstract class CartContractTest {

    /** Hook wariantu: {@code new <wariant>.CartDeskApp()}. */
    protected abstract CartDesk newDesk();

    /** Rozwiązanie: lista życzeń dodaje przez {@code Cart.add}, więc łączy pozycje i pilnuje limitu. */
    protected boolean wishlistEnforcesRules() {
        return false;
    }

    /** Rozwiązanie: {@code getItems()} zwraca widok tylko do odczytu. */
    protected boolean itemsAreReadOnly() {
        return false;
    }

    private final CartDesk desk = newDesk();
    private final String cart = desk.newCart("C1");

    private static void assertRejected(String message, Executable operation) {
        var error = assertThrows(IllegalArgumentException.class, operation);
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("strona produktu")
    class ProductPage {
        @Test
        @DisplayName("ten sam produkt dodany dwa razy to jedna pozycja z sumą sztuk")
        void sameProductIsMerged() {
            desk.addFromProductPage(cart, "KEY-01", 3);
            desk.addFromProductPage(cart, "KEY-01", 2);
            assertEquals(1, desk.lineCount(cart));
            assertEquals(5, desk.quantityOf(cart, "KEY-01"));
        }

        @Test
        @DisplayName("10 sztuk w dwóch dodaniach jest dozwolone - limit włącznie")
        void tenUnitsAreAllowed() {
            desk.addFromProductPage(cart, "KEY-01", 4);
            desk.addFromProductPage(cart, "KEY-01", 6);
            assertEquals(10, desk.quantityOf(cart, "KEY-01"));
        }

        /** Łapie naiwne przeniesienie, które sprawdza tylko ilość z bieżącego dodania. */
        @Test
        @DisplayName("6 + 5 sztuk jest odrzucone - limit dotyczy sumy, nie jednego dodania")
        void limitAppliesToTotalNotSingleAdd() {
            desk.addFromProductPage(cart, "KEY-01", 6);
            assertRejected("max 10 units of KEY-01 per cart", () -> desk.addFromProductPage(cart, "KEY-01", 5));
            assertEquals(6, desk.quantityOf(cart, "KEY-01"));
        }

        @Test
        @DisplayName("11 sztuk naraz jest odrzucone i koszyk zostaje pusty")
        void elevenAtOnceIsRejected() {
            assertRejected("max 10 units of KEY-01 per cart", () -> desk.addFromProductPage(cart, "KEY-01", 11));
            assertEquals(0, desk.lineCount(cart));
        }

        @Test
        @DisplayName("ilość musi być dodatnia")
        void quantityMustBePositive() {
            assertRejected("quantity must be positive", () -> desk.addFromProductPage(cart, "KEY-01", 0));
        }

        @Test
        @DisplayName("limit liczy się osobno dla każdego produktu")
        void limitIsPerProduct() {
            desk.addFromProductPage(cart, "KEY-01", 10);
            desk.addFromProductPage(cart, "MUG-02", 10);
            assertEquals(2, desk.lineCount(cart));
        }
    }

    @Nested
    @DisplayName("lista życzeń")
    class Wishlist {
        @Test
        @DisplayName("produkt już w koszyku: start tworzy drugą pozycję (luka), rozwiązanie łączy")
        void wishlistAndExistingProduct() {
            desk.addFromProductPage(cart, "KEY-01", 3);
            desk.moveFromWishlist(cart, "KEY-01", 2);
            assertEquals(5, desk.quantityOf(cart, "KEY-01"));
            assertEquals(wishlistEnforcesRules() ? 1 : 2, desk.lineCount(cart));
        }

        @Test
        @DisplayName("8 + 5 sztuk: start przyjmuje (luka), rozwiązanie odrzuca")
        void wishlistAndLimit() {
            desk.addFromProductPage(cart, "KEY-01", 8);
            if (wishlistEnforcesRules()) {
                assertRejected("max 10 units of KEY-01 per cart", () -> desk.moveFromWishlist(cart, "KEY-01", 5));
                assertEquals(8, desk.quantityOf(cart, "KEY-01"));
            } else {
                desk.moveFromWishlist(cart, "KEY-01", 5);
                assertEquals(13, desk.quantityOf(cart, "KEY-01"));
            }
        }
    }

    @Nested
    @DisplayName("kolekcja pozycji")
    class Items {
        @Test
        @DisplayName("getItems().add: start omija reguły, rozwiązanie rzuca UnsupportedOperationException")
        void exposedItemsBypassRulesUntilEncapsulated() {
            desk.addFromProductPage(cart, "KEY-01", 10);
            @SuppressWarnings("unchecked")
            List<Object> items = (List<Object>) desk.exposedItems(cart);
            Object item = items.getFirst();
            if (itemsAreReadOnly()) {
                assertThrows(UnsupportedOperationException.class, () -> items.add(item));
                assertEquals(10, desk.quantityOf(cart, "KEY-01"));
            } else {
                items.add(item);
                assertEquals(20, desk.quantityOf(cart, "KEY-01"));
            }
        }
    }
}
