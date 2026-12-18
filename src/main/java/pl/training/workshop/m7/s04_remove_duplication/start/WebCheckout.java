package pl.training.workshop.m7.s04_remove_duplication.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Sklep internetowy. Rabat ilościowy (5% od 10 sztuk) policzony na {@code double}, pętlą,
 * z zaokrągleniem przez {@code Math.round}. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj.
 */
public class WebCheckout implements Checkout {

    @Override
    public BigDecimal total(List<CartLine> lines) {
        double sum = 0;
        int items = 0;
        for (CartLine line : lines) {
            sum += line.price().doubleValue() * line.quantity();
            items += line.quantity();
        }
        if (items >= 10) {
            double discount = Math.round(sum * 5) / 100.0; // 5%, zaokrąglone do grosza
            sum = sum - discount;
        }
        return BigDecimal.valueOf(sum).setScale(2, RoundingMode.HALF_UP);
    }
}
