package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import pl.training.exercises.m6.ex06_shipping_quote_decorator.QuoteRequest;

/** Jedno miejsce składania dekoratorów. Kolejność jak w starym kodzie: pobranie liczy się bez soboty. */
class QuoteAssembler {
    Quote assemble(QuoteRequest request) {
        Quote quote = new CourierQuote();
        if (request.insurance()) {
            quote = new Insured(quote, request.parcelValue());
        }
        if (request.cashOnDelivery()) {
            quote = new CashOnDelivery(quote);
        }
        if (request.saturdayDelivery()) {
            quote = new SaturdayDelivery(quote);
        }
        return quote;
    }
}
