package pl.training.workshop.m4.s10_named_constants.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m4.s10_named_constants.CartItem;
import pl.training.workshop.m4.s10_named_constants.CartPricing;
import pl.training.workshop.m4.s10_named_constants.CartQuote;

/**
 * Krok 1: każdy literał sklasyfikowany (tabela w README), a teksty sterujące dostały nazwy. {@code "NEW"} i
 * {@code "PAID"} decydują o przebiegu programu, więc literówka w jednym miejscu to błąd, którego kompilator
 * nie zauważy. Dwie stałe jednego pojęcia (status) to sygnał brakującego typu wyliczeniowego (punkt 6.3).
 *
 * <p>{@code 0} i {@code 1} w pętli oraz {@code 100} przy procentach zostają: ich znaczenie wynika z zapisu.
 */
public class CartService implements CartPricing {

    private static final String STATUS_NEW = "NEW";
    private static final String STATUS_PAID = "PAID";

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartService() {
    }

    @Override
    public CartQuote quote(String status, List<CartItem> items) {
        if (STATUS_PAID.equals(status)) {
            throw new IllegalStateException("koszyk jest opłacony, ceny są zamrożone");
        }
        if (!STATUS_NEW.equals(status)) {
            throw new IllegalArgumentException("nieznany status koszyka: " + status);
        }
        if (items.size() > 10) {
            throw new IllegalStateException("koszyk może mieć najwyżej 10 pozycji");
        }
        int itemCount = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            itemCount += item.quantity();
            total = total.add(item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        if (itemCount >= 10) {
            total = total.multiply(BigDecimal.valueOf(0.95)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal percent = BigDecimal.ONE.subtract(BigDecimal.valueOf(0.95)).multiply(BigDecimal.valueOf(100));
            return new CartQuote(total, "rabat hurtowy " + percent.stripTrailingZeros().toPlainString() + "%");
        }
        return new CartQuote(total, "");
    }
}
