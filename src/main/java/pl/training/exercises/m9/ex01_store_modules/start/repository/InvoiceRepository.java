package pl.training.exercises.m9.ex01_store_modules.start.repository;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m9.ex01_store_modules.start.model.Invoice;

public class InvoiceRepository {

    private final List<Invoice> invoices = new ArrayList<>();

    public String nextNumber() {
        return "FV/" + (invoices.size() + 1);
    }

    public void save(Invoice invoice) {
        invoices.add(invoice);
    }

    public Invoice findByOrderId(String orderId) {
        for (Invoice invoice : invoices) {
            if (invoice.getOrderId().equals(orderId)) {
                return invoice;
            }
        }
        return null;
    }
}
