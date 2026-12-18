package pl.training.workshop.m9.s09_modular_monolith.step2.invoicing;

import java.time.Clock;
import java.time.LocalDateTime;

import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyDb;

/** Faktury: VAT liczony i zaokrąglany osobno dla każdej linii (jak w {@code legacy/ShopManager}). */
public class InvoiceService {
    private final Clock clock;
    private int invoiceSeq = 0;

    public InvoiceService(Clock clock) {
        this.clock = clock;
    }

    public String issueInvoice(String orderId) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null || (int) o[5] == 0 || (int) o[5] == 3) {
            return "ERR cannot invoice";
        }
        invoiceSeq++;
        String number = "FV/" + LocalDateTime.now(clock).getYear() + "/" + String.format("%04d", invoiceSeq);
        String[] skus = (String[]) o[2];
        int[] qty = (int[]) o[3];
        double net = 0;
        double vat = 0;
        for (int i = 0; i < skus.length; i++) {
            Object[] p = LegacyDb.PRODUCTS.get(skus[i]);
            double lineNet = (double) p[2] * qty[i];
            double rate = (int) p[3] == 2 ? 0.05 : 0.23;
            net += lineNet;
            vat += Math.round(lineNet * rate * 100) / 100.0;
        }
        double gross = Math.round((net + vat) * 100) / 100.0;
        LegacyDb.INVOICES.put(number, new Object[]{number, orderId, net, vat, gross});
        return number;
    }
}
