package pl.training.workshop.m3.s02d_isp.step1;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import pl.training.workshop.m3.s02d_isp.Correction;
import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.InvoiceId;
import pl.training.workshop.m3.s02d_isp.Order;

/** Implementacja faktur w pamięci. W całej scenie się nie zmienia - zmieniają się typy, od których zależą klienci. */
final class InvoiceRegistry implements InvoiceService {
    private static final int PAYMENT_DAYS = 14;

    private final Clock clock;
    private final Map<InvoiceId, Invoice> invoices = new LinkedHashMap<>();
    private int sequence;

    InvoiceRegistry(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Invoice issue(Order order) {
        LocalDate today = LocalDate.now(clock);
        InvoiceId id = new InvoiceId("FV/" + today.getYear() + "/" + ++sequence);
        Invoice invoice = new Invoice(id, order.id(), order.amount(), today, today.plusDays(PAYMENT_DAYS), false);
        invoices.put(id, invoice);
        return invoice;
    }

    @Override
    public void correct(InvoiceId id, Correction correction) {
        Invoice old = find(id);
        invoices.put(id, new Invoice(id, old.orderId(), correction.newAmount(), old.issued(), old.due(), old.paid()));
    }

    @Override
    public List<Invoice> unpaid(LocalDate dueBefore) {
        List<Invoice> result = new ArrayList<>();
        for (Invoice invoice : invoices.values()) {
            if (!invoice.paid() && invoice.due().isBefore(dueBefore)) {
                result.add(invoice);
            }
        }
        return result;
    }

    @Override
    public BigDecimal monthlyRevenue(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;
        for (Invoice invoice : invoices.values()) {
            if (YearMonth.from(invoice.issued()).equals(month)) {
                total = total.add(invoice.amount());
            }
        }
        return total;
    }

    /** Spoza interfejsu: import wyciągu bankowego. */
    void markPaid(InvoiceId id) {
        Invoice old = find(id);
        invoices.put(id, new Invoice(id, old.orderId(), old.amount(), old.issued(), old.due(), true));
    }

    private Invoice find(InvoiceId id) {
        Invoice invoice = invoices.get(id);
        if (invoice == null) {
            throw new NoSuchElementException("unknown invoice " + id.value());
        }
        return invoice;
    }
}
