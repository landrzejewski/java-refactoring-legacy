package pl.training.workshop.m7.s03_break_responsibilities.step1;

import pl.training.workshop.m7.s03_break_responsibilities.OrderRequest;
import pl.training.workshop.m7.s03_break_responsibilities.RequestLine;

/** Reguły poprawności zamówienia. Aktor: dział obsługi klienta. Wydzielone z {@code OrderPlacement} bez zmian. */
class OrderValidator {

    void check(OrderRequest request) {
        if (request.customerEmail() == null || !request.customerEmail().contains("@")) {
            throw new IllegalArgumentException("invalid email: " + request.customerEmail());
        }
        if (request.lines().isEmpty()) {
            throw new IllegalArgumentException("order has no lines");
        }
        for (RequestLine line : request.lines()) {
            if (line.quantity() <= 0 || line.quantity() > 99) {
                throw new IllegalArgumentException("invalid quantity for " + line.sku() + ": " + line.quantity());
            }
        }
    }
}
