package pl.training.workshop.m7.s07_arrowhead.start;

import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.Order;
import pl.training.workshop.m7.s07_arrowhead.RefundResult;

/**
 * Zwrot pieniędzy za zamówienie. Strzałka (Arrowhead): cztery poziomy zagnieżdżenia, właściwa praca
 * na najgłębszym, jedna zmienna wyniku i jeden punkt wyjścia, bo na końcu wynik trafia do dziennika audytu.
 */
public class RefundService {
    private final List<RefundResult> auditLog;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundService(List<RefundResult> auditLog) {
        this.auditLog = auditLog;
    }

    public RefundResult refund(Order order, long amountGrosze) {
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
        auditLog.add(result);
        return result;
    }
}
