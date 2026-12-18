package pl.training.workshop.m5.s00b_dispatch_overloading.step2;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s00b_dispatch_overloading.PaymentInfo;
import pl.training.workshop.m5.s00b_dispatch_overloading.SettlementOperations;

/**
 * Krok 2: opłaty liczy nadpisane {@code payment.fee()}. Listy są jeszcze osobne - ich scalenie to następny krok,
 * bezpieczny dopiero teraz.
 */
public class BatchSettlement implements SettlementOperations {
    private final List<CardPayment> cards = new ArrayList<>();
    private final List<BlikPayment> bliks = new ArrayList<>();
    private final List<Payment> cashOnDelivery = new ArrayList<>();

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
            total = total.add(payment.fee());
        }
        for (BlikPayment payment : bliks) {
            total = total.add(payment.fee());
        }
        for (Payment payment : cashOnDelivery) {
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
