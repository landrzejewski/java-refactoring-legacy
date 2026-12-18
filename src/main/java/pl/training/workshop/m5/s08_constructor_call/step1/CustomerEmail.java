package pl.training.workshop.m5.s08_constructor_call.step1;

import pl.training.workshop.m5.s08_constructor_call.CustomerMessage;

/**
 * Krok 1: wspólna klasa bazowa (Extract Superclass) z polami {@code recipient} i {@code subject}. Konstruktor
 * tylko przypisuje parametry - nie woła żadnej metody, którą podklasa mogłaby nadpisać.
 */
public abstract class CustomerEmail implements CustomerMessage {
    private final String recipient;
    private final String subject;

    protected CustomerEmail(String recipient, String subject) {
        this.recipient = recipient;
        this.subject = subject;
    }

    @Override
    public final String recipient() {
        return recipient;
    }

    @Override
    public final String subject() {
        return subject;
    }
}
