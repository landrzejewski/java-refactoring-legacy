package pl.training.exercises.m7.ex03_return_request_handler.solution;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import pl.training.exercises.m7.ex03_return_request_handler.ReturnRequest;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnedItem;

/** Czy zwrot przysługuje. Aktor: dział obsługi klienta. */
class ReturnEligibility {

    void check(ReturnRequest request, LocalDate today) {
        if (request.items().isEmpty()) {
            throw new IllegalArgumentException("nothing to return");
        }
        long days = ChronoUnit.DAYS.between(request.deliveredOn(), today);
        if (days > 14) {
            throw new IllegalArgumentException("return window closed: " + days + " days since delivery");
        }
        for (ReturnedItem item : request.items()) {
            if (item.quantity() <= 0) {
                throw new IllegalArgumentException("invalid quantity for " + item.sku());
            }
        }
    }
}
