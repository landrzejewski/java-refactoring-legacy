package pl.training.workshop.m6.s15b_visitor_sealed;

import java.math.BigDecimal;

/**
 * Pozycja koszyka w postaci, w jakiej przychodzi z API sklepu. Kontrakt sceny: nie zmieniaj.
 *
 * <p>Klasy pozycji ({@code Book}, {@code Food}, {@code GiftCard}) są w każdym wariancie osobno, bo ostatni
 * krok zapieczętowuje ich hierarchię ({@code sealed}), a to wymaga jednego pakietu. Dlatego testy opisują
 * pozycje tym rekordem, a wariant sam tworzy z niego swoje obiekty.
 */
public record CartLine(ItemKind kind, String name, BigDecimal net) {
    public static CartLine book(String title, String net) {
        return new CartLine(ItemKind.BOOK, title, new BigDecimal(net));
    }

    public static CartLine food(String name, String net) {
        return new CartLine(ItemKind.FOOD, name, new BigDecimal(net));
    }

    public static CartLine giftCard(String net) {
        return new CartLine(ItemKind.GIFT_CARD, "karta podarunkowa", new BigDecimal(net));
    }
}
