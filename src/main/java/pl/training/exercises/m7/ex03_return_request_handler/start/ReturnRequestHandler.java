package pl.training.exercises.m7.ex03_return_request_handler.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import pl.training.exercises.m7.ex03_return_request_handler.Mailer;
import pl.training.exercises.m7.ex03_return_request_handler.RefundGateway;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnHandling;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnRequest;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnResult;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnedItem;

/**
 * Obsługa zgłoszenia zwrotu w jednej metodzie z sekcjami trzech działów. Tu pracujesz.
 * Nie zmieniaj tylko sygnatury konstruktora - używają go testy.
 */
public class ReturnRequestHandler implements ReturnHandling {
    private final RefundGateway gateway;
    private final Mailer mailer;

    public ReturnRequestHandler(RefundGateway gateway, Mailer mailer) {
        this.gateway = gateway;
        this.mailer = mailer;
    }

    @Override
    public ReturnResult handle(ReturnRequest request, LocalDate today) {
        // --- czy zwrot przysługuje (dział obsługi klienta) ---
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

        // --- kwota zwrotu (dział finansów) ---
        BigDecimal amount = BigDecimal.ZERO;
        for (ReturnedItem item : request.items()) {
            BigDecimal value = item.paidUnitPrice().multiply(BigDecimal.valueOf(item.quantity()));
            if (item.opened()) {
                value = value.subtract(value.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP));
            }
            amount = amount.add(value);
        }
        gateway.refund(request.orderId(), amount);

        // --- wiadomość (dział marketingu) ---
        BigDecimal fee = BigDecimal.ZERO;
        BigDecimal back = BigDecimal.ZERO;
        for (ReturnedItem item : request.items()) {
            BigDecimal value = item.paidUnitPrice().multiply(BigDecimal.valueOf(item.quantity()));
            if (item.opened()) {
                BigDecimal f = value.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
                fee = fee.add(f);
                value = value.subtract(f);
            }
            back = back.add(value);
        }
        String body = "Zwrot zamówienia " + request.orderId() + " przyjęty. Oddamy " + back
                + " zł w ciągu 5 dni roboczych.";
        if (fee.signum() > 0) {
            body += " Potrąciliśmy " + fee + " zł za otwarte opakowania.";
        }
        mailer.send(request.customerEmail(), "Zwrot " + request.orderId(), body);

        return new ReturnResult(amount);
    }
}
