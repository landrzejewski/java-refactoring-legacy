package pl.training.workshop.m6.s06_decorator;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s06 start")
final class StartTest extends CartLinesContractTest {
    @Override
    protected CartLines newCart() {
        return new pl.training.workshop.m6.s06_decorator.start.Cart();
    }
}
