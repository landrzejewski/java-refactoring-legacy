package pl.training.workshop.m7.s12_middle_man;

/**
 * Kontrakt sceny: to, co sklep robi dla klientów, widziane przez testy we wszystkich wariantach. Implementuje go
 * klasa {@code Shop} wariantu, która składa obiekty (jak {@code main}). Nie zmieniaj.
 */
public interface ShopFront {
    /** Etykieta na paczkę dla zamówienia złożonego przez klienta. */
    String shippingLabel(String orderId, Customer customer);

    /** Adres, na który idzie potwierdzenie zamówienia. */
    String confirmationRecipient(long customerId);

    /** Oznaczenie klienta na stronie konta. */
    String loyaltyBadge(long customerId);
}
