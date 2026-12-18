package pl.training.workshop.m4.s05_move;

/** Wysyłka poczty. Kontrakt sceny - nie zmieniaj. */
public interface Mailer {
    void send(String to, String text);
}
