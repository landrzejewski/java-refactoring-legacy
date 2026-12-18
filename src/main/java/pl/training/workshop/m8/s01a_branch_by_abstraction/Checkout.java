package pl.training.workshop.m8.s01a_branch_by_abstraction;

/**
 * Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem. Nie zmieniaj go.
 * Punkt wejścia wariantu to konstruktor {@code CheckoutService(Properties config)}.
 */
public interface Checkout {
    Quote quote(Cart cart);
}
