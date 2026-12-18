package pl.training.workshop.m9.s10_microservice_readiness.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m9.s10_microservice_readiness.PaymentOutcome;
import pl.training.workshop.m9.s10_microservice_readiness.Shop;
import pl.training.workshop.m9.s10_microservice_readiness.Transport;
import pl.training.workshop.m9.s10_microservice_readiness.start.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s10_microservice_readiness.start.payments.PaymentService;

/**
 * Start: moduł lojalności działa w procesie za portem {@code LoyaltyPort}. {@code ShopApp} składa moduły.
 *
 * <p>Punkt wejścia testów: konstruktor {@code ShopApp(Transport)} - nie zmieniaj go. Transport nie jest tu
 * jeszcze używany: ruch do usługi zdalnej kieruje dopiero krok 3, a sygnatura musi być ta sama w każdym kroku.
 */
public class ShopApp implements Shop {
    private final LoyaltyProgram loyalty = new LoyaltyProgram();
    private final PaymentService payments;

    public ShopApp(Transport transport) {
        payments = new PaymentService(loyalty);
    }

    @Override
    public PaymentOutcome pay(String orderId, String customerId, BigDecimal total) {
        return payments.pay(orderId, customerId, total);
    }

    @Override
    public int balance(String customerId) {
        return loyalty.balance(customerId);
    }

    @Override
    public List<String> discrepancies() {
        return List.of();
    }
}
