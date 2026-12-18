package pl.training.exercises.m6.ex13_return_lines.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex13_return_lines.RefundGateway;
import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/**
 * Rozwiązanie: jedna metoda zwrotu dla jednej pozycji i dla grupy. Reguła „przyjmij towar, odejmij
 * opłatę raz, przelej resztę, jeśli jest dodatnia” jest zapisana w jednym miejscu.
 *
 * <p>Opłata i przelew zostały tutaj, poza kompozytem. Kompozyt, który wołałby zwrot na każdej pozycji,
 * pobrałby opłatę i zlecił przelew tyle razy, ile jest pozycji.
 */
class ReturnService {
    private static final BigDecimal HANDLING_FEE = new BigDecimal("9.99");

    private final Warehouse warehouse;
    private final RefundGateway gateway;

    ReturnService(Warehouse warehouse, RefundGateway gateway) {
        this.warehouse = warehouse;
        this.gateway = gateway;
    }

    BigDecimal process(String orderId, Returnable returned) {
        returned.restock(warehouse);
        BigDecimal refund = returned.value().subtract(HANDLING_FEE);
        if (refund.signum() <= 0) {
            return new BigDecimal("0.00");
        }
        gateway.refund(orderId, refund);
        return refund;
    }
}
