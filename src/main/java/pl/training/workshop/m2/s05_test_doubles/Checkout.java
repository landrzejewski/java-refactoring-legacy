package pl.training.workshop.m2.s05_test_doubles;

/** Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem CheckoutService. Nie zmieniaj. */
public interface Checkout {
    /** Obciąża kartę kwotą brutto, zapisuje zamówienie i wysyła potwierdzenie - w tej kolejności. */
    OrderId checkout(Cart cart, String card, String email);
}
