package pl.training.workshop.m4.s02_extract_variable_constant;

/** Kontrakt sceny: testy wyceniają przez ten interfejs każdy wariant (start, step1...). Nie zmieniaj go. */
public interface Pricing {
    Quote quote(OrderRequest order, Customer customer);
}
