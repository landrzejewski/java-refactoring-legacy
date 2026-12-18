package pl.training.workshop.m5.s00b_dispatch_overloading.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s00b_dispatch_overloading.PaymentInfo;
import pl.training.workshop.m5.s00b_dispatch_overloading.SettlementOperations;

/**
 * Krok 3: jedna lista {@code List<Payment>}. Scalenie jest bezpieczne dopiero po kroku 2: przy przeciążeniach
 * pętla po {@code List<Payment>} wybierałaby zawsze {@code fee(Payment)}, także dla karty i BLIK.
 */
public class BatchSettlement implements SettlementOperations {
    private final List<Payment> payments = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BatchSettlement() {
    }

    @Override
    public PaymentInfo addCard(String id, BigDecimal amount) {
        return add(new CardPayment(id, amount));
    }

    @Override
    public PaymentInfo addBlik(String id, BigDecimal amount) {
        return add(new BlikPayment(id, amount));
    }

    @Override
    public PaymentInfo addCashOnDelivery(String id, BigDecimal amount) {
        return add(new Payment(id, amount));
    }

    @Override
    public BigDecimal totalFees() {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : payments) {
            total = total.add(payment.fee());
        }
        return total;
    }

    @Override
    public BigDecimal feeOf(String paymentId) {
        return find(paymentId).fee(); // typ zmiennej Payment nie ma już znaczenia
    }

    @Override
    public String confirmationLine(String paymentId) {
        Payment payment = find(paymentId);
        return paymentId + ": " + payment.feeDescription() + " " + feeOf(paymentId) + " zł";
    }

    private Payment add(Payment payment) {
        payments.add(payment);
        return payment;
    }

    private Payment find(String paymentId) {
        for (Payment payment : payments) {
            if (payment.id().equals(paymentId)) {
                return payment;
            }
        }
        throw new IllegalArgumentException("no payment " + paymentId);
    }
}
