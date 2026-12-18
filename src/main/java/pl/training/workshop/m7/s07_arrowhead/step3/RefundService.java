package pl.training.workshop.m7.s07_arrowhead.step3;

import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.Order;
import pl.training.workshop.m7.s07_arrowhead.RefundResult;

/**
 * Krok 3: kolejne dwa warunki jako strażnicy, w tej samej kolejności co w start:
 * {@code !isPaid()} przed kwotą, a {@code amount > 0} odwrócone na {@code amount <= 0}.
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
        if (!order.isPaid()) {
            return RefundResult.NOT_PAID;
        }
        if (amountGrosze <= 0) {
            return RefundResult.INVALID_AMOUNT;
        }
        RefundResult result;
        if (amountGrosze <= order.paidAmount()) {
            order.refund(amountGrosze);
            result = RefundResult.OK;
        } else {
            result = RefundResult.EXCEEDS_PAID;
        }
        return result;
    }
}
