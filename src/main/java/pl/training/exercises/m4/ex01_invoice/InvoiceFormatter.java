package pl.training.exercises.m4.ex01_invoice;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko tę metodę. */
public interface InvoiceFormatter {

    String format(InvoiceData invoice);
}
