package pl.training.workshop.m6.s08_observer;

/** Poczta (moduł powiadomień). Może zgłosić wyjątek, gdy serwer poczty jest niedostępny. */
public interface Mailer {
    void send(String to, String text);
}
