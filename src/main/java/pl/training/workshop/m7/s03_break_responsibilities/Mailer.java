package pl.training.workshop.m7.s03_break_responsibilities;

/** Wysyłka wiadomości e-mail do klientów. Nie zmieniaj. */
public interface Mailer {
    void send(String to, String subject, String body);
}
