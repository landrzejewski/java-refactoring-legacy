package pl.training.workshop.m7.s10_god_class.step3;

import java.util.Locale;

/**
 * Powiadomienia klientów i magazynu, wydzielone z {@code ShopManager}. Najbliższa zmiana zlecona przez dział
 * marketingu (nowe treści, SMS przy płatności) dotyczy tylko tej klasy. Treści i kanały przeniesione
 * BEZ ZMIAN - łącznie z formatem kwot ({@code %.2f} przy zamówieniu, surowy {@code double} przy płatności).
 *
 * <p>Metody przyjmują jeszcze wiersz klienta {@code Object[]} (kolumny: 1 imię, 2 e-mail, 3 telefon).
 */
final class NotificationCenter {

    void lowStock(String sku, Object left) {
        LegacyMailer.send("magazyn@shop.example", "Niski stan", sku + " zostało " + left);
    }

    void orderPlaced(Object[] c, String id, double total) {
        LegacyMailer.send((String) c[2], "Zamowienie " + id,
                "Dziekujemy " + c[1] + ", do zaplaty " + String.format(Locale.ROOT, "%.2f", total) + " zl");
    }

    void paymentReceived(Object[] c, String orderId, double total, int points) {
        LegacyMailer.send((String) c[2], "Platnosc " + orderId, "Otrzymalismy " + total + " zl, punkty: " + points);
    }

    void shipped(Object[] c, String orderId, String carrier) {
        if (c[3] != null && !((String) c[3]).isBlank()) {
            LegacyMailer.send("sms:" + c[3], "Wysylka", "Paczka " + orderId + " w drodze (" + carrier + ")");
        } else {
            LegacyMailer.send((String) c[2], "Wysylka " + orderId, "Paczka w drodze (" + carrier + ")");
        }
    }
}
