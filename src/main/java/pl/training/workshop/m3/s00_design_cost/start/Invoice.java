package pl.training.workshop.m3.s00_design_cost.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Line;

/** Faktura. Druga kopia reguły VAT: switch i stawki w procentach. */
class Invoice {
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    String summary(List<Line> lines) {
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal vat = BigDecimal.ZERO;
        for (Line line : lines) {
            int percent;
            switch (line.category()) {
                case BOOK:
                    percent = 5;
                    break;
                case FOOD:
                    percent = 8;
                    break;
                default:
                    percent = 23;
            }
            net = net.add(line.net());
            vat = vat.add(line.net().multiply(BigDecimal.valueOf(percent)).divide(HUNDRED, 2, RoundingMode.HALF_UP));
        }
        return "Netto: " + net.setScale(2, RoundingMode.HALF_UP) + "\n"
                + "VAT: " + vat + "\n"
                + "Brutto: " + net.add(vat).setScale(2, RoundingMode.HALF_UP);
    }
}
