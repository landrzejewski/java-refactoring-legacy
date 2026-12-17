package pl.training.exercises.m9.ex01_store_modules.solution.invoicing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import pl.training.exercises.m9.ex01_store_modules.solution.ordering.OrderDetails;
import pl.training.exercises.m9.ex01_store_modules.solution.ordering.Ordering;

/** API modułu fakturowania. Czyta zamówienia tylko przez API modułu zamówień. */
public final class Invoicing {

    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.23");

    private final Ordering ordering;
    private final InvoiceRepository invoices = new InvoiceRepository();

    public Invoicing(Ordering ordering) {
        this.ordering = ordering;
    }

    public String issue(String orderId) {
        Optional<OrderDetails> found = ordering.details(orderId);
        if (found.isEmpty()) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (found.get().cancelled()) {
            return "ERROR: zamowienie anulowane";
        }
        Optional<Invoice> existing = invoices.findByOrderId(orderId);
        if (existing.isPresent()) {
            return existing.get().content();
        }
        String number = invoices.nextNumber();
        Invoice invoice = new Invoice(number, orderId, render(number, found.get()));
        invoices.save(invoice);
        ordering.markInvoiced(orderId);
        return invoice.content();
    }

    private static String render(String number, OrderDetails order) {
        StringBuilder text = new StringBuilder();
        text.append("FAKTURA ").append(number).append(" do zamowienia ").append(order.id()).append("\n");
        text.append("Klient: ").append(order.customer()).append("\n");
        BigDecimal gross = order.shipping();
        for (OrderDetails.Line line : order.lines()) {
            BigDecimal value = line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
            text.append(line.name()).append(" x").append(line.quantity())
                    .append(" po ").append(money(line.unitPrice()))
                    .append(" = ").append(money(value)).append("\n");
            gross = gross.add(value);
        }
        gross = money(gross);
        BigDecimal net = gross.divide(VAT_FACTOR, 2, RoundingMode.HALF_UP);
        text.append("Dostawa: ").append(order.shipping()).append("\n");
        text.append("Brutto: ").append(gross).append(", netto: ").append(net)
                .append(", VAT: ").append(gross.subtract(net)).append("\n");
        return text.toString();
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
