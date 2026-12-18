package pl.training.workshop.m2.s01_observable_behavior;

/** Baza zamówień i klientów sklepu (zależność zarządzana przez aplikację). Nie zmieniaj. */
public interface OrderBook {
    OrderData order(String orderId);

    /** Adres e-mail klienta albo {@code null}, gdy klienta nie ma w bazie (styl starego kodu). */
    String customerEmail(String customerId);

    void markPaid(String orderId);
}
