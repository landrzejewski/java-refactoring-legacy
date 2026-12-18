package pl.training.workshop.m9.s10_microservice_readiness.start.payments;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m9.s10_microservice_readiness.AwardResult;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyPort;
import pl.training.workshop.m9.s10_microservice_readiness.PaymentOutcome;

/** Płatności: po przyjęciu płatności zleca naliczenie punktów przez port - nie zna implementacji lojalności. */
public class PaymentService {
    private final Map<String, BigDecimal> paidOrders = new LinkedHashMap<>();
    private final LoyaltyPort loyalty;

    public PaymentService(LoyaltyPort loyalty) {
        this.loyalty = loyalty;
    }

    public PaymentOutcome pay(String orderId, String customerId, BigDecimal total) {
        paidOrders.put(orderId, total);
        AwardResult award = loyalty.award(orderId, customerId, total);
        return new PaymentOutcome(orderId, award);
    }
}
