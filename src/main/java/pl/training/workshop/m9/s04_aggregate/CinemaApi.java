package pl.training.workshop.m9.s04_aggregate;

import java.util.List;

/** Stabilny kontrakt sceny: rezerwacja miejsc na jeden seans w dwóch kanałach sprzedaży. */
public interface CinemaApi {
    String boxOffice(String customer, List<String> seats);

    String web(String customer, List<String> seats);

    String cancel(String reservationId);

    List<String> takenSeats();
}
