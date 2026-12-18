package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Line;

/** Koszyk. Nie zna stawek - pyta {@link TaxPolicy}. */
class Cart {
    private final TaxPolicy tax;

    Cart(TaxPolicy tax) {
        this.tax = tax;
    }

    BigDecimal total(List<Line> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (Line line : lines) {
            total = total.add(tax.gross(line));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
