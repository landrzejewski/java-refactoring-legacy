package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Line;

/** Faktura. Nie zna stawek - pyta {@link TaxPolicy}. */
class Invoice {
    private final TaxPolicy tax;

    Invoice(TaxPolicy tax) {
        this.tax = tax;
    }

    String summary(List<Line> lines) {
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal vat = BigDecimal.ZERO;
        for (Line line : lines) {
            net = net.add(line.net());
            vat = vat.add(tax.vat(line));
        }
        return "Netto: " + net.setScale(2, RoundingMode.HALF_UP) + "\n"
                + "VAT: " + vat + "\n"
                + "Brutto: " + net.add(vat).setScale(2, RoundingMode.HALF_UP);
    }
}
