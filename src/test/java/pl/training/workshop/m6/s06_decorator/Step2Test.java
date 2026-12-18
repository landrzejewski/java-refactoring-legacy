package pl.training.workshop.m6.s06_decorator;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s06 step2")
final class Step2Test extends CartLinesContractTest {
    @Override
    protected CartLines newCart() {
        return new pl.training.workshop.m6.s06_decorator.step2.Cart();
    }
}
