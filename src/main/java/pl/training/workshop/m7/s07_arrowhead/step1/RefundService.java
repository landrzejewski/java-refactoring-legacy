package pl.training.workshop.m7.s07_arrowhead.step1;

import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.Order;
import pl.training.workshop.m7.s07_arrowhead.RefundResult;

/**
 * Krok 1: Extract Method - decyzja przeniesiona do {@code attempt}, zapis do dziennika zostaje w {@code refund}.
 * Dopiero teraz wczesny {@code return} w {@code attempt} nie może pominąć audytu.
 */
public class RefundService {
    private final List<RefundResult> auditLog;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundService(List<RefundResult> auditLog) {
        this.auditLog = auditLog;
    }

    public RefundResult refund(Order order, long amountGrosze) {
        RefundResult result = attempt(order, amountGrosze);
        auditLog.add(result); // wykonywane dla każdego wyniku - dlatego zostaje tutaj, poza attempt
        return result;
    }

    private RefundResult attempt(Order order, long amountGrosze) {
        RefundResult result;
        if (order != null) {
            if (order.isPaid()) {
                if (amountGrosze > 0) {
                    if (amountGrosze <= order.paidAmount()) {
                        order.refund(amountGrosze);
                        result = RefundResult.OK;
                    } else {
                        result = RefundResult.EXCEEDS_PAID;
                    }
                } else {
                    result = RefundResult.INVALID_AMOUNT;
                }
            } else {
                result = RefundResult.NOT_PAID;
            }
        } else {
            result = RefundResult.NO_ORDER;
        }
        return result;
    }
}
