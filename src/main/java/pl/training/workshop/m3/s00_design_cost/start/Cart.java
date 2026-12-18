package pl.training.workshop.m3.s00_design_cost.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Category;
import pl.training.workshop.m3.s00_design_cost.Line;

/** Koszyk. Pierwsza kopia reguły VAT: łańcuch if/else i stawki jako ułamki. */
class Cart {

    BigDecimal total(List<Line> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (Line line : lines) {
            BigDecimal rate;
            if (line.category() == Category.BOOK) {
                rate = new BigDecimal("0.05");
            } else if (line.category() == Category.FOOD) {
                rate = new BigDecimal("0.08");
            } else {
                rate = new BigDecimal("0.23");
            }
            BigDecimal vat = line.net().multiply(rate).setScale(2, RoundingMode.HALF_UP);
            total = total.add(line.net()).add(vat);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
