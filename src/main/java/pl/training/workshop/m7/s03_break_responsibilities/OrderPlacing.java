package pl.training.workshop.m7.s03_break_responsibilities;

/** Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem {@code OrderPlacement}. Nie zmieniaj. */
public interface OrderPlacing {
    Confirmation place(OrderRequest request);
}
