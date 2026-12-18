package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

/** Drukarka etykiet. Pyta wycenę przez interfejs, nie sprawdza klasy obiektu. */
public class LabelPrinter {
    public String label(Quote quote) {
        return "KURIER | " + (quote.collectsPayment() ? "POBRANIE" : "OPŁACONA");
    }
}
