package pl.training.workshop.m6.s06_decorator;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s06 step3")
final class Step3Test extends CartLinesContractTest {
    @Override
    protected CartLines newCart() {
        return new pl.training.workshop.m6.s06_decorator.step3.Cart();
    }
}
