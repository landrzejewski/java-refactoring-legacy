package pl.training.workshop.m7.s01_break_dependencies.start;

/**
 * Stary klient poczty wołany statycznie. Wywołanie statyczne nie jest szwem (slajd 7.1): implementację
 * ustala miejsce wywołania, więc test nie może jej podmienić. Serwer SMTP jest osiągalny tylko z produkcji.
 */
final class Mailer {
    private Mailer() {
    }

    static void send(String to, String text) {
        throw new IllegalStateException("SMTP server smtp.shop.example unreachable (mail to " + to + ")");
    }
}
