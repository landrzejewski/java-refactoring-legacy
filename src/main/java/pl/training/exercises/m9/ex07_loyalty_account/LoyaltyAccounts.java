package pl.training.exercises.m9.ex07_loyalty_account;

/**
 * Kontrakt ćwiczenia: dwie ścieżki wykorzystania punktów i odczyt salda. Nie zmieniaj go.
 *
 * <p>Niezmienniki konta lojalnościowego: saldo nigdy nie jest ujemne, a klient wykorzystuje najwyżej
 * 200 punktów dziennie (dzień według zegara aplikacji, limit wspólny dla wszystkich kanałów).
 */
public interface LoyaltyAccounts {
    void earn(String customerId, int points);

    /** Klient płaci punktami przy kasie sklepu. */
    void redeemAtCheckout(String customerId, int points);

    /** Konsultant infolinii wymienia punkty na bon dla klienta. */
    void redeemByHotline(String customerId, int points);

    int balance(String customerId);
}
