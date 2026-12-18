package pl.training.workshop.m7.s03_break_responsibilities;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s03 step4")
final class Step4Test extends OrderPlacementContractTest {
    @Override
    protected OrderPlacing newPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer) {
        return new pl.training.workshop.m7.s03_break_responsibilities.step4.OrderPlacement(prices, stock, orders, mailer);
    }
}
