package pl.training.exercises.m6.ex06_shipping_quote_decorator;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex06 solution")
final class SolutionTest extends QuotesContractTest {
    @Override
    protected Quotes newQuotes() {
        return new pl.training.exercises.m6.ex06_shipping_quote_decorator.solution.QuoteService();
    }
}
