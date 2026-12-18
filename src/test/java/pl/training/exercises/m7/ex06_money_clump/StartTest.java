package pl.training.exercises.m7.ex06_money_clump;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m7.ex06_money_clump.start.CheckoutPayments;
import pl.training.exercises.m7.ex06_money_clump.start.PaymentGateway;

@DisplayName("m7/ex06 start")
final class StartTest extends PaymentGatewayContractTest {
    @Override
    protected String authorize(String orderId, BigDecimal amount, String currency) {
        return new PaymentGateway(journal).authorize(orderId, amount, currency);
    }

    @Override
    protected String charge(String orderId, BigDecimal amount, String currency) {
        return new PaymentGateway(journal).charge(orderId, amount, currency);
    }

    @Override
    protected String refund(String orderId, BigDecimal amount, String currency) {
        return new PaymentGateway(journal).refund(orderId, amount, currency);
    }

    @Override
    protected String checkout(String orderId, BigDecimal amount, String currency) {
        return new CheckoutPayments(new PaymentGateway(journal)).pay(orderId, amount, currency);
    }
}
