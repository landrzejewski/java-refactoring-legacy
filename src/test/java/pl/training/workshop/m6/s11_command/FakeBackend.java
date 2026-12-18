package pl.training.workshop.m6.s11_command;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.support.EventLog;

/** Odbiorcy w pamięci: zamówienia, zwroty i faktury zapisujące skutki w {@link EventLog}. */
final class FakeBackend implements Orders, Payments, Invoices {
    final EventLog log = new EventLog();
    private final Map<String, String> statuses = new LinkedHashMap<>();
    private int invoiceSeq;

    void given(String orderId, String status) {
        statuses.put(orderId, status);
    }

    @Override
    public String create(String customer, String sku, int quantity) {
        String id = "ZAM-" + (statuses.size() + 1);
        statuses.put(id, "NEW");
        log.record("create " + id + " " + customer + " " + sku + " x" + quantity);
        return id;
    }

    @Override
    public String status(String orderId) {
        return statuses.get(orderId);
    }

    @Override
    public void cancel(String orderId) {
        statuses.put(orderId, "CANCELLED");
        log.record("cancel " + orderId);
    }

    @Override
    public void refund(String orderId) {
        log.record("refund " + orderId);
    }

    @Override
    public String issue(String orderId) {
        String number = "FV/2026/" + String.format("%04d", ++invoiceSeq);
        log.record("invoice " + number + " " + orderId);
        return number;
    }
}
