package pl.training.exercises.m6.ex06_shipping_quote_decorator.start;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex06_shipping_quote_decorator.QuoteRequest;
import pl.training.exercises.m6.ex06_shipping_quote_decorator.Quotes;

/** Punkt wejścia testów. Nie zmieniaj sygnatury konstruktora. */
public class QuoteService implements Quotes {
    private final LabelPrinter printer = new LabelPrinter();

    public QuoteService() {
    }

    @Override
    public BigDecimal price(QuoteRequest request) {
        return quote(request).price();
    }

    @Override
    public String summary(QuoteRequest request) {
        return quote(request).summary();
    }

    @Override
    public String label(QuoteRequest request) {
        return printer.label(quote(request));
    }

    private ShippingQuote quote(QuoteRequest request) {
        return new ShippingQuote(request.parcelValue(), request.insurance(), request.cashOnDelivery(),
                request.saturdayDelivery());
    }
}
