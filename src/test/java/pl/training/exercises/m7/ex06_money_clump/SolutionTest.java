package pl.training.exercises.m7.ex06_money_clump;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m7.ex06_money_clump.solution.CheckoutPayments;
import pl.training.exercises.m7.ex06_money_clump.solution.Money;
import pl.training.exercises.m7.ex06_money_clump.solution.PaymentGateway;

@DisplayName("m7/ex06 solution")
final class SolutionTest extends PaymentGatewayContractTest {
    @Override
    protected String authorize(String orderId, BigDecimal amount, String currency) {
        return new PaymentGateway(journal).authorize(orderId, new Money(amount, currency));
    }

    @Override
    protected String charge(String orderId, BigDecimal amount, String currency) {
        return new PaymentGateway(journal).charge(orderId, new Money(amount, currency));
    }

    @Override
    protected String refund(String orderId, BigDecimal amount, String currency) {
        return new PaymentGateway(journal).refund(orderId, new Money(amount, currency));
    }

    @Override
    protected String checkout(String orderId, BigDecimal amount, String currency) {
        return new CheckoutPayments(new PaymentGateway(journal)).pay(orderId, amount, currency);
    }

    @Test
    @DisplayName("Money jest obiektem wartości: równość po zawartości")
    void moneyIsEqualByValue() {
        assertEquals(new Money(new BigDecimal("1.00"), "PLN"), new Money(new BigDecimal("1.00"), "PLN"));
    }
}
