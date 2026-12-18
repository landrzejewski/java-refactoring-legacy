package pl.training.exercises.m2.ex01_refund_effects.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m2.ex01_refund_effects.Ledger;
import pl.training.exercises.m2.ex01_refund_effects.RefundGateway;
import pl.training.exercises.m2.ex01_refund_effects.Refunds;
import pl.training.exercises.m2.ex01_refund_effects.ReturnBook;
import pl.training.exercises.m2.ex01_refund_effects.ReturnData;
import pl.training.exercises.m2.ex01_refund_effects.SmsSender;

/**
 * Rozwiązanie: metoda {@link #refund(String)} to lista skutków w kolejności z kontraktu, a każdy skutek ma
 * własną metodę. Zmieniła się tylko struktura - kolejność skutków, komunikaty, format wiersza księgowego
 * i zależność SMS od ustawień regionalnych zostały takie jak w start.
 */
public class RefundService implements Refunds {
    private static final BigDecimal OPENED_PACKAGE_FACTOR = new BigDecimal("0.85");
    private static final BigDecimal SMALL_ORDER_LIMIT = new BigDecimal("100.00");
    private static final BigDecimal RETURN_SHIPPING = new BigDecimal("9.99");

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
        ReturnData request = refundableReturn(returnId);
        BigDecimal amount = computeRefund(request);
        gateway.refund(request.orderId(), amount);
        recordCorrection(request, amount);
        book.markRefunded(returnId);
        notifyCustomer(request, amount);
        return amount;
    }

    /** Oba wyjątki przed jakimkolwiek skutkiem zewnętrznym - moment zgłoszenia należy do zachowania. */
    private ReturnData refundableReturn(String returnId) {
        ReturnData request = book.find(returnId);
        if (request == null) {
            throw new IllegalArgumentException("Unknown return: " + returnId);
        }
        if (book.isRefunded(returnId)) {
            throw new IllegalStateException("Return " + returnId + " already refunded");
        }
        return request;
    }

    private BigDecimal computeRefund(ReturnData request) {
        BigDecimal amount = request.paid();
        if (request.opened()) {
            amount = amount.multiply(OPENED_PACKAGE_FACTOR).setScale(2, RoundingMode.HALF_UP);
        }
        // próg liczony od zapłaconej kwoty, nie od kwoty po potrąceniu - tak jak w start
        if (request.paid().compareTo(SMALL_ORDER_LIMIT) < 0) {
            amount = amount.subtract(RETURN_SHIPPING);
        }
        return amount.signum() < 0 ? BigDecimal.ZERO.setScale(2) : amount;
    }

    private void recordCorrection(ReturnData request, BigDecimal amount) {
        ledger.append("KOREKTA;" + request.id() + ";" + request.orderId() + ";" + amount.negate().toPlainString());
    }

    private void notifyCustomer(ReturnData request, BigDecimal amount) {
        // %.2f bez Locale - jak w start; ujednolicenie formatu byłoby zmianą zachowania
        sms.send(request.phone(), "Zwrot " + String.format("%.2f", amount) + " zl za " + request.orderId());
    }
}
