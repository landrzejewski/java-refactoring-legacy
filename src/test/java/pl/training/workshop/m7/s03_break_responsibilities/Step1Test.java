package pl.training.workshop.m7.s03_break_responsibilities;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s03 step1")
final class Step1Test extends OrderPlacementContractTest {
    @Override
    protected OrderPlacing newPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer) {
        return new pl.training.workshop.m7.s03_break_responsibilities.step1.OrderPlacement(prices, stock, orders, mailer);
    }
}
