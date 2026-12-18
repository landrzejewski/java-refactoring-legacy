package pl.training.exercises.m7.ex03_return_request_handler.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m7.ex03_return_request_handler.ReturnRequest;
import pl.training.exercises.m7.ex03_return_request_handler.ReturnedItem;

/** Kwota zwrotu i opłata za otwarte opakowania (15% na linii). Aktor: dział finansów. */
class RefundCalculator {

    Refund refundFor(ReturnRequest request) {
        BigDecimal amount = BigDecimal.ZERO;
        BigDecimal fee = BigDecimal.ZERO;
        for (ReturnedItem item : request.items()) {
            BigDecimal value = item.paidUnitPrice().multiply(BigDecimal.valueOf(item.quantity()));
            if (item.opened()) {
                BigDecimal lineFee = value.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
                fee = fee.add(lineFee);
                value = value.subtract(lineFee);
            }
            amount = amount.add(value);
        }
        return new Refund(amount, fee);
    }
}
