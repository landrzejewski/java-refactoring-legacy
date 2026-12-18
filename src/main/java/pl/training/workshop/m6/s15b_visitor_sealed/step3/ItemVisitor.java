package pl.training.workshop.m6.s15b_visitor_sealed.step3;

/**
 * Odwiedzający (Visitor): jedna metoda dla każdej klasy pozycji (slajd 6.15).
 *
 * <p>Nowa klasa pozycji musi zaimplementować {@code accept}, a to wymaga nowej metody {@code visitX}
 * - kompilator wskaże wtedy każdego odwiedzającego, który jej nie obsługuje.
 */
interface ItemVisitor<R> {
    R visitBook(Book book);

    R visitFood(Food food);

    R visitGiftCard(GiftCard card);
}
