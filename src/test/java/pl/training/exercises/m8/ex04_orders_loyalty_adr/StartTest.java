package pl.training.exercises.m8.ex04_orders_loyalty_adr;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex04 start")
final class StartTest extends OrdersLoyaltyContractTest {
    @Override
    protected Shop shop() {
        return pl.training.exercises.m8.ex04_orders_loyalty_adr.start.ShopModules.create();
    }
}
