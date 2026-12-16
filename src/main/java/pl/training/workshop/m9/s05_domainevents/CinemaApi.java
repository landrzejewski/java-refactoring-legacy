package pl.training.workshop.m9.s05_domainevents;

import java.util.List;

/** Stabilny kontrakt sceny. deliverEvents uruchamia dostarczanie zdarzeń; w start i step1 nie ma czego dostarczać. */
public interface CinemaApi {
    String book(String email, int amount);

    String pay(String bookingId);

    void deliverEvents();

    String status(String bookingId);

    int points(String email);

    List<String> mails();

    List<String> cardCharges();
}
