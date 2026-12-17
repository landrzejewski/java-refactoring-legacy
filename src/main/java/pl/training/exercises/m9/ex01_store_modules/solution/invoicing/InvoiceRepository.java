package pl.training.exercises.m9.ex01_store_modules.solution.invoicing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class InvoiceRepository {

    private final List<Invoice> invoices = new ArrayList<>();

    String nextNumber() {
        return "FV/" + (invoices.size() + 1);
    }

    void save(Invoice invoice) {
        invoices.add(invoice);
    }

    Optional<Invoice> findByOrderId(String orderId) {
        return invoices.stream().filter(invoice -> invoice.orderId().equals(orderId)).findFirst();
    }
}
