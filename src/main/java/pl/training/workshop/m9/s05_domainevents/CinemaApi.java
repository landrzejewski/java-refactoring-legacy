package pl.training.workshop.m9.s05_domainevents;

import java.util.List;

/**
 * Stabilny kontrakt sceny. {@code deliverEvents} uruchamia dostarczanie zdarzeń. W start i step1 nie ma czego
 * dostarczać, bo wszystko dzieje się od razu w {@code pay}. Od kroku 2 punkty i maile pojawiają się dopiero po
 * {@code deliverEvents}, dlatego S05EquivalenceTest woła je przed porównaniem stanu.
 */
public interface CinemaApi {
    String book(String email, int amount);

    String pay(String bookingId);

    void deliverEvents();

    String status(String bookingId);

    int points(String email);

    List<String> mails();

    List<String> cardCharges();
}
