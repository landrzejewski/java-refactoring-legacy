package pl.training.workshop.m4.s04_rename;

/**
 * Kontrakt sceny: publiczne API programu lojalnościowego. Korzystają z niego inne moduły i inne zespoły
 * (w scenie: testy), których kodu nie kontrolujemy. Dlatego {@code calc} musi działać we wszystkich
 * wariantach - stara nazwa zostaje, dopóki są wywołania. Nie zmieniaj tego interfejsu.
 */
public interface LoyaltyApi {
    /** Ile punktów da zamówienie. Nazwa historyczna, nowe wywołania w naszym kodzie mają jej nie używać. */
    int calc(Order order);

    void award(Order order);

    int balance(String customerId);

    /** Konto w formacie JSON dla systemu CRM. Klucze są częścią formatu - CRM ich szuka. */
    String exportAccount(String customerId);
}
