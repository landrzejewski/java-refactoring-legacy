package pl.training.exercises.m2.ex01_refund_effects.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m2.ex01_refund_effects.Ledger;
import pl.training.exercises.m2.ex01_refund_effects.RefundGateway;
import pl.training.exercises.m2.ex01_refund_effects.Refunds;
import pl.training.exercises.m2.ex01_refund_effects.ReturnBook;
import pl.training.exercises.m2.ex01_refund_effects.ReturnData;
import pl.training.exercises.m2.ex01_refund_effects.SmsSender;

/**
 * Start: cały zwrot w jednej metodzie. Zanim cokolwiek wyodrębnisz, wypisz jej skutki obserwowalne
 * (tabela w README) i sprawdź, który test pilnuje każdego z nich.
 */
public class RefundService implements Refunds {
    private final ReturnBook book;
    private final RefundGateway gateway;
    private final Ledger ledger;
    private final SmsSender sms;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundService(ReturnBook book, RefundGateway gateway, Ledger ledger, SmsSender sms) {
        this.book = book;
        this.gateway = gateway;
        this.ledger = ledger;
        this.sms = sms;
    }

    @Override
    public BigDecimal refund(String returnId) {
        ReturnData r = book.find(returnId);
        if (r == null) {
            throw new IllegalArgumentException("Unknown return: " + returnId);
        }
        if (book.isRefunded(returnId)) {
            throw new IllegalStateException("Return " + returnId + " already refunded");
        }
        BigDecimal a = r.paid();
        if (r.opened()) {
            // 15% za otwarte opakowanie
            a = a.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP);
        }
        if (r.paid().compareTo(new BigDecimal("100.00")) < 0) {
            // koszt odesłania przy małych zamówieniach
            a = a.subtract(new BigDecimal("9.99"));
        }
        if (a.signum() < 0) {
            a = BigDecimal.ZERO.setScale(2);
        }
        gateway.refund(r.orderId(), a);
        ledger.append("KOREKTA;" + returnId + ";" + r.orderId() + ";" + a.negate().toPlainString());
        book.markRefunded(returnId);
        sms.send(r.phone(), "Zwrot " + String.format("%.2f", a) + " zl za " + r.orderId());
        return a;
    }
}
