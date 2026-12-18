package pl.training.workshop.m5.s09_sealed.step3;

/**
 * Krok 2: hierarchia zamknięta. Lista podtypów jest częścią deklaracji, a rekordy są niejawnie {@code final}.
 * Podtypy muszą leżeć w tym samym pakiecie (kod bez modułów). Klasa spoza listy {@code permits} - także w innym
 * repozytorium - przestaje się kompilować: zamknięcie istniejącej hierarchii psuje jej zewnętrzne podklasy.
 */
public sealed interface PaymentMethod permits Card, Transfer, Blik {
}
