package pl.training.exercises.m3.ex01a_free_shipping.start;

import java.math.BigDecimal;
import java.util.List;

/** Koszyk. Reguła darmowej dostawy, postać pierwsza: pętla i porównanie z 200.00. */
class CartPage {

    BigDecimal shipping(List<BigDecimal> linePrices) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal price : linePrices) {
            sum = sum.add(price);
        }
        if (sum.compareTo(new BigDecimal("200.00")) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return new BigDecimal("14.99");
    }
}
