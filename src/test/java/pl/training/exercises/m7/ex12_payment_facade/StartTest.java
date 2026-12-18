package pl.training.exercises.m7.ex12_payment_facade;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m7.ex12_payment_facade.start.checkout.CheckoutService;
import pl.training.exercises.m7.ex12_payment_facade.start.checkout.OrderTracking;
import pl.training.exercises.m7.ex12_payment_facade.start.payments.PaymentFacade;

@DisplayName("m7/ex12 start")
final class StartTest extends PaymentFacadeContractTest {
    @Override
    protected String pay(PaymentGateway gateway, String orderId, BigDecimal amount) {
        return new CheckoutService(new PaymentFacade(gateway)).pay(orderId, amount);
    }

    @Override
    protected String paymentStatus(PaymentGateway gateway, String authorizationId) {
        return new OrderTracking(new PaymentFacade(gateway)).paymentStatus(authorizationId);
    }
}
