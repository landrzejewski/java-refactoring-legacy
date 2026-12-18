package pl.training.workshop.m3.s02d_isp.step3;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import pl.training.workshop.m3.s02d_isp.BillingDesk;
import pl.training.workshop.m3.s02d_isp.Correction;
import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.InvoiceId;
import pl.training.workshop.m3.s02d_isp.Order;

/** Składa klientów faktur wokół JEDNEJ implementacji {@link InvoiceRegistry}. */
public final class ShopBilling implements BillingDesk {
    private final InvoiceRegistry registry;
    private final OrderFulfilment fulfilment;
    private final DebtCollection collection;
    private final MonthlyReport report;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopBilling(Clock clock) {
        this.registry = new InvoiceRegistry(clock);
        this.fulfilment = new OrderFulfilment(registry);
        this.collection = new DebtCollection(registry);
        this.report = new MonthlyReport(registry);
    }

    @Override
    public Invoice fulfil(Order order) {
        return fulfilment.fulfil(order);
    }

    @Override
    public void correct(InvoiceId id, Correction correction) {
        fulfilment.correct(id, correction);
    }

    @Override
    public void markPaid(InvoiceId id) {
        registry.markPaid(id);
    }

    @Override
    public BigDecimal revenue(YearMonth month) {
        return report.revenue(month);
    }

    @Override
    public List<String> reminders(LocalDate today) {
        return collection.reminders(today);
    }
}
