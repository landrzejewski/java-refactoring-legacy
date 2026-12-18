package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex06_shipping_quote_decorator.QuoteRequest;
import pl.training.exercises.m6.ex06_shipping_quote_decorator.Quotes;

/** Punkt wejścia testów. */
public class QuoteService implements Quotes {
    private final QuoteAssembler assembler = new QuoteAssembler();
    private final LabelPrinter printer = new LabelPrinter();

    public QuoteService() {
    }

    @Override
    public BigDecimal price(QuoteRequest request) {
        return assembler.assemble(request).price();
    }

    @Override
    public String summary(QuoteRequest request) {
        return assembler.assemble(request).summary();
    }

    @Override
    public String label(QuoteRequest request) {
        return printer.label(assembler.assemble(request));
    }
}
