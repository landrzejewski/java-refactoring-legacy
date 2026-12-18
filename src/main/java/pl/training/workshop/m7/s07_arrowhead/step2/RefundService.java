package pl.training.workshop.m7.s07_arrowhead.step2;

import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.Order;
import pl.training.workshop.m7.s07_arrowhead.RefundResult;

/**
 * Krok 2: najbardziej zewnętrzny warunek odwrócony w klauzulę strażniczą ({@code order == null}).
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
        if (order == null) {
            return RefundResult.NO_ORDER;
        }
        RefundResult result;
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
        return result;
    }
}
