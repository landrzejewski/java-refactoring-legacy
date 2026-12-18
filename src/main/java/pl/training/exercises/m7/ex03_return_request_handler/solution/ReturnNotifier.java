package pl.training.exercises.m7.ex03_return_request_handler.solution;

import pl.training.exercises.m7.ex03_return_request_handler.Mailer;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnRequest;

/** Treść wiadomości o zwrocie. Aktor: dział marketingu. Dostaje gotowy {@link Refund}, niczego nie liczy. */
class ReturnNotifier {
    private final Mailer mailer;

    ReturnNotifier(Mailer mailer) {
        this.mailer = mailer;
    }

    void returnAccepted(ReturnRequest request, Refund refund) {
        String body = "Zwrot zamówienia " + request.orderId() + " przyjęty. Oddamy " + refund.amount()
                + " zł w ciągu 5 dni roboczych.";
        if (refund.restockingFee().signum() > 0) {
            body += " Potrąciliśmy " + refund.restockingFee() + " zł za otwarte opakowania.";
        }
        mailer.send(request.customerEmail(), "Zwrot " + request.orderId(), body);
    }
}
