package pl.training.workshop.m7.s07_arrowhead.step4;

import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.Order;
import pl.training.workshop.m7.s07_arrowhead.RefundResult;

/**
 * Krok 4: ostatnie porównanie odwrócone ({@code <=} na {@code >}) i zmienna wyniku znika.
 * Ścieżka podstawowa leży na końcu metody, bez wcięć.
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
        if (amountGrosze > order.paidAmount()) { // zaprzeczenie <= to >, nie >=
            return RefundResult.EXCEEDS_PAID;
        }
        order.refund(amountGrosze);
        return RefundResult.OK;
    }
}
