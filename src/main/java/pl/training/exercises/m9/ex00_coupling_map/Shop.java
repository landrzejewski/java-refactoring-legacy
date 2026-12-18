package pl.training.exercises.m9.ex00_coupling_map;

/**
 * Kontrakt ćwiczenia: operacje sklepu, przez które testy rozmawiają z wariantem. Implementuje go {@code ShopApp}
 * w pakiecie wariantu - nie zmieniaj interfejsu ani konstruktora {@code ShopApp(Database)}.
 */
public interface Shop {
    /** Pusty telefon albo pusty e-mail oznacza brak tego kanału kontaktu. */
    void registerCustomer(String customerId, String email, String phone);

    /** Zwraca numer zamówienia, np. {@code O-1}. */
    String placeOrder(String customerId, String address);

    void markPaid(String orderId);

    /** Nadaje paczkę i zwraca numer przesyłki, np. {@code TRK-1}. */
    String ship(String orderId);
}
