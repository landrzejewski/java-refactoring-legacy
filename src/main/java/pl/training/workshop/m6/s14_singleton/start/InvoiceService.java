package pl.training.workshop.m6.s14_singleton.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Linie faktury. Zależność od rejestru stawek ukryta w treści metody. */
public class InvoiceService {

    public String invoiceLine(String sku, String category, BigDecimal net) {
        BigDecimal rate = TaxRegistry.getInstance().rateFor(category);
        BigDecimal vat = net.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return sku + " net " + net + " VAT " + rate.movePointRight(2).stripTrailingZeros().toPlainString() + "% "
                + vat + " gross " + net.add(vat);
    }
}
