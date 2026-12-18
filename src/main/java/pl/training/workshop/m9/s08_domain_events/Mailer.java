package pl.training.workshop.m9.s08_domain_events;

/** Zewnętrzny serwer poczty. Wysłanego e-maila nie da się cofnąć. */
public interface Mailer {
    void send(String to, String text);
}
