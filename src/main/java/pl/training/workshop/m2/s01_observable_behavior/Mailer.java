package pl.training.workshop.m2.s01_observable_behavior;

/** Serwer poczty. Wysłanej wiadomości nie da się cofnąć. Nie zmieniaj. */
public interface Mailer {
    void send(String to, String subject, String body);
}
