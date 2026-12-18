package pl.training.exercises.m9.ex02_anemic_cart;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex02 start")
final class StartTest extends CartContractTest {
    @Override
    protected CartDesk newDesk() {
        return new pl.training.exercises.m9.ex02_anemic_cart.start.CartDeskApp();
    }
}
