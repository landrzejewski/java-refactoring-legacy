package pl.training.exercises.m9.ex02_anemic_cart;

import java.util.List;

/**
 * Kontrakt ćwiczenia: wejścia, którymi sklep zmienia koszyk. Implementuje go {@code CartDeskApp} w pakiecie
 * wariantu - nie zmieniaj interfejsu ani bezparametrowego konstruktora {@code CartDeskApp()}.
 */
public interface CartDesk {
    /** Zakłada pusty koszyk i zwraca jego numer, np. {@code K-1}. */
    String newCart(String customerId);

    /** Przycisk „Dodaj do koszyka” na stronie produktu. */
    void addFromProductPage(String cartId, String sku, int quantity);

    /** Przycisk „Przenieś do koszyka” na liście życzeń. */
    void moveFromWishlist(String cartId, String sku, int quantity);

    /** Łączna liczba sztuk produktu w koszyku (ze wszystkich pozycji). */
    int quantityOf(String cartId, String sku);

    int lineCount(String cartId);

    /** To, co zwraca {@code Cart.getItems()}: test sprawdza, czy przez kolekcję da się ominąć reguły. */
    List<?> exposedItems(String cartId);
}
