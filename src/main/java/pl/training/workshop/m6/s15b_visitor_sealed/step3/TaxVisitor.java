package pl.training.workshop.m6.s15b_visitor_sealed.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Operacja „podatek” przeniesiona z łańcucha {@code instanceof} do odwiedzającego.
 *
 * <p>Karta podarunkowa zwraca {@code BigDecimal.ZERO} (skala 0), dokładnie jak start. „Ujednolicenie”
 * do {@code 0.00} zmieniłoby sumę VAT na paragonie z samymi kartami - test {@code giftCardTaxIsExactlyZero}.
 */
class TaxVisitor implements ItemVisitor<BigDecimal> {
    static final BigDecimal REDUCED_RATE = new BigDecimal("0.05");
    static final BigDecimal FOOD_RATE = new BigDecimal("0.08");

    @Override
    public BigDecimal visitBook(Book book) {
        return book.net().multiply(REDUCED_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal visitFood(Food food) {
        return food.net().multiply(FOOD_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal visitGiftCard(GiftCard card) {
        return BigDecimal.ZERO;
    }
}
