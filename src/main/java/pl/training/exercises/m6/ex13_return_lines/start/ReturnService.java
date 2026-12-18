package pl.training.exercises.m6.ex13_return_lines.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m6.ex13_return_lines.RefundGateway;
import pl.training.exercises.m6.ex13_return_lines.ReturnLine;
import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/**
 * Start: osobna metoda dla jednej pozycji i osobna dla listy. Obie przyjmują towar na magazyn,
 * liczą wartość, odejmują opłatę manipulacyjną i zlecają przelew - ta sama reguła zapisana dwa razy.
 *
 * <p>Regulamin: opłata manipulacyjna 9,99 zł jest pobierana RAZ za operację zwrotu, niezależnie od
 * liczby pozycji. Jeśli wartość zwrotu nie przekracza opłaty, klient nie dostaje przelewu.
 */
class ReturnService {
    private static final BigDecimal HANDLING_FEE = new BigDecimal("9.99");

    private final Warehouse warehouse;
    private final RefundGateway gateway;

    ReturnService(Warehouse warehouse, RefundGateway gateway) {
        this.warehouse = warehouse;
        this.gateway = gateway;
    }

    BigDecimal returnLine(String orderId, ReturnLine line) {
        warehouse.restock(line.sku(), line.quantity());
        BigDecimal value = line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
        BigDecimal refund = value.subtract(HANDLING_FEE);
        if (refund.signum() <= 0) {
            return new BigDecimal("0.00");
        }
        gateway.refund(orderId, refund);
        return refund;
    }

    BigDecimal returnLines(String orderId, List<ReturnLine> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("nothing to return for " + orderId);
        }
        BigDecimal value = BigDecimal.ZERO;
        for (ReturnLine line : lines) {
            warehouse.restock(line.sku(), line.quantity());
            value = value.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal refund = value.subtract(HANDLING_FEE);
        if (refund.signum() <= 0) {
            return new BigDecimal("0.00");
        }
        gateway.refund(orderId, refund);
        return refund;
    }
}
