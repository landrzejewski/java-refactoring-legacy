package pl.training.exercises.m9.ex08_shipment_events;

/** Zewnętrzny serwer poczty. Wysłanego e-maila nie da się cofnąć. */
public interface Mailer {
    void send(String to, String text);
}
