package pl.training.workshop.m7.s07_arrowhead;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie zwrotu przed spłaszczeniem warunków. Każdy wynik, kolejność strażników przy wielu naruszeniach,
 * granice kwoty i wpis audytu dla każdej ścieżki. Wspólne dla start i wszystkich kroków.
 */
abstract class RefundContractTest {
    private final List<RefundResult> audit = new ArrayList<>();

    protected abstract Refunds service(List<RefundResult> auditLog);

    /** Wspólny typ wariantów: wystarczy jedna metoda. */
    protected interface Refunds {
        RefundResult refund(Order order, long amountGrosze);
    }

    private RefundResult refund(Order order, long amount) {
        return service(audit).refund(order, amount);
    }

    private static Order paid(long amount) {
        return new Order("ZAM-1", true, amount);
    }

    @Test
    @DisplayName("brak zamówienia - NO_ORDER")
    void noOrder() {
        assertEquals(RefundResult.NO_ORDER, refund(null, 100));
    }

    @Test
    @DisplayName("nieopłacone - NOT_PAID")
    void notPaid() {
        assertEquals(RefundResult.NOT_PAID, refund(new Order("ZAM-2", false, 0), 100));
    }

    @Test
    @DisplayName("ujemna kwota - INVALID_AMOUNT")
    void negativeAmount() {
        assertEquals(RefundResult.INVALID_AMOUNT, refund(paid(5000), -100));
    }

    /** Łapie odwrócenie {@code amount > 0} jako {@code amount < 0}. */
    @Test
    @DisplayName("kwota zero - INVALID_AMOUNT (granica)")
    void zeroAmount() {
        assertEquals(RefundResult.INVALID_AMOUNT, refund(paid(5000), 0));
    }

    @Test
    @DisplayName("więcej niż zapłacono - EXCEEDS_PAID i bez zwrotu")
    void exceedsPaid() {
        Order order = paid(5000);
        assertEquals(RefundResult.EXCEEDS_PAID, refund(order, 5001));
        assertEquals(5000, order.paidAmount());
    }

    @Test
    @DisplayName("poprawny zwrot - OK i kwota do zwrotu maleje")
    void ok() {
        Order order = paid(5000);
        assertEquals(RefundResult.OK, refund(order, 1200));
        assertEquals(3800, order.paidAmount());
    }

    /** Łapie odwrócenie {@code <=} jako {@code >=} zamiast {@code >}: równość trafiłaby do EXCEEDS_PAID. */
    @Test
    @DisplayName("zwrot całej zapłaty (kwota == zapłacono) - OK (granica)")
    void refundOfWholePaymentIsOk() {
        Order order = paid(5000);
        assertEquals(RefundResult.OK, refund(order, 5000));
        assertEquals(0, order.paidAmount());
    }

    /** Łapie zamianę kolejności strażników: sprawdzenie kwoty przed opłaceniem dałoby INVALID_AMOUNT. */
    @Test
    @DisplayName("nieopłacone z ujemną kwotą - NOT_PAID (kolejność strażników)")
    void unpaidWithNegativeAmountReportsNotPaid() {
        assertEquals(RefundResult.NOT_PAID, refund(new Order("ZAM-3", false, 0), -100));
    }

    /** Łapie wczesny {@code return} w metodzie, która sama zapisuje audyt: wczesne wyniki by go pominęły. */
    @Test
    @DisplayName("wpis audytu dla każdego wyniku, także wczesnych")
    void everyResultIsAudited() {
        Refunds service = service(audit);
        service.refund(null, 100);
        service.refund(new Order("ZAM-2", false, 0), 100);
        service.refund(paid(5000), 0);
        service.refund(paid(5000), 9999);
        service.refund(paid(5000), 100);
        assertEquals(List.of(RefundResult.NO_ORDER, RefundResult.NOT_PAID, RefundResult.INVALID_AMOUNT,
                RefundResult.EXCEEDS_PAID, RefundResult.OK), audit);
    }
}
