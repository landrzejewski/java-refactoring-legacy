package pl.training.workshop.m4.s06_extract_class;

/**
 * Kontrakt sceny: publiczne API zamówienia dotyczące kontaktu z klientem. Klienci {@code Order} korzystają
 * z tych metod i po wyodrębnieniu klasy mają działać bez zmian. Nie zmieniaj go.
 */
public interface OrderContact {
    String customerName();

    String customerEmail();

    String customerPhone();

    boolean marketingConsent();

    /** Adres do wyświetlenia na ekranie: pierwsza litera, trzy gwiazdki, domena. */
    String maskedEmail();

    /** Klient zmienia adres e-mail. Pusty adres jest odrzucany. */
    void changeEmail(String email);
}
