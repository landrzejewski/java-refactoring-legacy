package pl.training.workshop.m5.s00b_dispatch_overloading.step1;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s00b_dispatch_overloading.PaymentInfo;
import pl.training.workshop.m5.s00b_dispatch_overloading.SettlementOperations;

/**
 * Start: trzy osobne listy, bo tylko wtedy kompilator wybiera właściwe przeciążenie {@code fee(...)}.
 * Wyszukanie płatności po identyfikatorze zwraca typ {@code Payment}, więc {@code feeOf} musi rzutować.
 */
public class BatchSettlement implements SettlementOperations {
    private final List<CardPayment> cards = new ArrayList<>();
    private final List<BlikPayment> bliks = new ArrayList<>();
    private final List<Payment> cashOnDelivery = new ArrayList<>();
    private final PaymentFeeCalculator calculator = new PaymentFeeCalculator();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BatchSettlement() {
    }

    @Override
    public PaymentInfo addCard(String id, BigDecimal amount) {
        CardPayment payment = new CardPayment(id, amount);
        cards.add(payment);
        return payment;
    }

    @Override
    public PaymentInfo addBlik(String id, BigDecimal amount) {
        BlikPayment payment = new BlikPayment(id, amount);
        bliks.add(payment);
        return payment;
    }

    @Override
    public PaymentInfo addCashOnDelivery(String id, BigDecimal amount) {
        Payment payment = new Payment(id, amount);
        cashOnDelivery.add(payment);
        return payment;
    }

    @Override
    public BigDecimal totalFees() {
        BigDecimal total = BigDecimal.ZERO;
        for (CardPayment payment : cards) {
            total = total.add(calculator.fee(payment));
        }
        for (BlikPayment payment : bliks) {
            total = total.add(calculator.fee(payment));
        }
        for (Payment payment : cashOnDelivery) {
            total = total.add(calculator.fee(payment));
        }
        return total;
    }

    @Override
    public BigDecimal feeOf(String paymentId) {
        Payment payment = find(paymentId);
        // bez rzutowania kompilator wybrałby fee(Payment) także dla karty i BLIK
        if (payment instanceof CardPayment card) {
            return calculator.fee(card);
        }
        if (payment instanceof BlikPayment blik) {
            return calculator.fee(blik);
        }
        return calculator.fee(payment);
    }

    @Override
    public String confirmationLine(String paymentId) {
        Payment payment = find(paymentId);
        return paymentId + ": " + payment.feeDescription() + " " + feeOf(paymentId) + " zł";
    }

    private Payment find(String paymentId) {
        List<Payment> all = new ArrayList<>();
        all.addAll(cards);
        all.addAll(bliks);
        all.addAll(cashOnDelivery);
        for (Payment payment : all) {
            if (payment.id().equals(paymentId)) {
                return payment;
            }
        }
        throw new IllegalArgumentException("no payment " + paymentId);
    }
}
