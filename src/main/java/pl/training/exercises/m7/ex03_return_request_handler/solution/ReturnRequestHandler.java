package pl.training.exercises.m7.ex03_return_request_handler.solution;

import java.time.LocalDate;

import pl.training.exercises.m7.ex03_return_request_handler.Mailer;
import pl.training.exercises.m7.ex03_return_request_handler.RefundGateway;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnHandling;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnRequest;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnResult;

/**
 * Rozwiązanie: koordynator. Ustala kolejność - uprawnienie, kwota, wypłata, wiadomość - i przekazuje wyniki.
 * Wiadomość idzie dopiero po udanej wypłacie, tak jak w start.
 */
public class ReturnRequestHandler implements ReturnHandling {
    private final ReturnEligibility eligibility;
    private final RefundCalculator calculator;
    private final ReturnNotifier notifier;
    private final RefundGateway gateway;

    public ReturnRequestHandler(RefundGateway gateway, Mailer mailer) {
        this(new ReturnEligibility(), new RefundCalculator(), new ReturnNotifier(mailer), gateway);
    }

    ReturnRequestHandler(ReturnEligibility eligibility, RefundCalculator calculator, ReturnNotifier notifier,
                         RefundGateway gateway) {
        this.eligibility = eligibility;
        this.calculator = calculator;
        this.notifier = notifier;
        this.gateway = gateway;
    }

    @Override
    public ReturnResult handle(ReturnRequest request, LocalDate today) {
        eligibility.check(request, today);               // obsługa klienta
        Refund refund = calculator.refundFor(request);   // finanse
        gateway.refund(request.orderId(), refund.amount());
        notifier.returnAccepted(request, refund);        // marketing, po udanej wypłacie
        return new ReturnResult(refund.amount());
    }
}
