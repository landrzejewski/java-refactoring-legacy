package pl.training.exercises.m6.ex06_shipping_quote_decorator.start;

/** Drukarka etykiet. Kurier musi wiedzieć, czy pobrać pieniądze od odbiorcy. */
public class LabelPrinter {
    public String label(ShippingQuote quote) {
        return "KURIER | " + (quote.isCashOnDelivery() ? "POBRANIE" : "OPŁACONA");
    }
}
