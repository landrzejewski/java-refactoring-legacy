package pl.training.exercises.m7.ex03_return_request_handler;

/** Wysyłka wiadomości do klientów. Nie zmieniaj. */
public interface Mailer {
    void send(String to, String subject, String body);
}
