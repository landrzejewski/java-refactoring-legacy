package pl.training.workshop.m6.s07_state;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s07 step2")
final class Step2Test extends OrderStateContractTest {
    @Override
    protected OrderOperations newOrder(String id, BigDecimal total, Payments payments) {
        return new pl.training.workshop.m6.s07_state.step2.Order(id, total, payments);
    }
}
