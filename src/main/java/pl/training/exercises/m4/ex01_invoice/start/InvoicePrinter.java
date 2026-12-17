package pl.training.exercises.m4.ex01_invoice.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m4.ex01_invoice.InvoiceData;
import pl.training.exercises.m4.ex01_invoice.InvoiceFormatter;

public class InvoicePrinter implements InvoiceFormatter {

    @Override
    public String format(InvoiceData d) {
        StringBuilder s = new StringBuilder();
        s.append("FAKTURA ").append(d.number()).append("\n");
        s.append("Nabywca: ").append(d.buyer()).append("\n");
        BigDecimal a = BigDecimal.ZERO;
        BigDecimal b = BigDecimal.ZERO;
        int i = 0;
        StringBuilder tmp = new StringBuilder();
        for (InvoiceData.Item it : d.items()) {
            i++;
            BigDecimal n = it.unitPrice().multiply(BigDecimal.valueOf(it.quantity()));
            BigDecimal r;
            if (it.category().equals("FOOD")) {
                r = new BigDecimal("0.08");
            } else if (it.category().equals("BOOK")) {
                r = new BigDecimal("0.05");
            } else {
                r = new BigDecimal("0.23");
            }
            BigDecimal v = n.multiply(r).setScale(2, RoundingMode.HALF_UP);
            tmp.append(i).append(". ").append(it.name()).append(" x").append(it.quantity())
                    .append(" netto ").append(n.setScale(2, RoundingMode.HALF_UP))
                    .append(" VAT ").append(r.multiply(new BigDecimal("100")).intValue()).append("% ").append(v)
                    .append(" brutto ").append(n.add(v).setScale(2, RoundingMode.HALF_UP)).append("\n");
            a = a.add(n);
            b = b.add(v);
        }
        BigDecimal g = a.add(b).setScale(2, RoundingMode.HALF_UP);
        int t = 14;
        if (g.compareTo(new BigDecimal("5000")) > 0) {
            t = 30;
        }
        s.append("Data wystawienia: ").append(d.issued())
                .append(", termin platnosci: ").append(d.issued().plusDays(t)).append("\n");
        s.append(tmp);
        s.append("Razem netto: ").append(a.setScale(2, RoundingMode.HALF_UP))
                .append(", VAT: ").append(b.setScale(2, RoundingMode.HALF_UP))
                .append(", brutto: ").append(g).append("\n");
        if (a.compareTo(new BigDecimal("1000")) >= 0) {
            BigDecimal x = g.multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP);
            s.append("Rabat 3%: ").append(x).append("\n");
            s.append("Do zaplaty: ").append(g.subtract(x)).append("\n");
        } else {
            s.append("Do zaplaty: ").append(g).append("\n");
        }
        return s.toString();
    }
}
