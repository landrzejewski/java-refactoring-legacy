package pl.training.workshop.m9.s03_boundedcontexts;

/** Stabilny kontrakt sceny: plakat (repertuar), cena biletu (sprzedaż), rozliczenie z dystrybutorem (rozliczenia). */
public interface CinemaApi {
    String poster(String screeningId);

    String ticketPrice(String screeningId, int row);

    String settle(String screeningId, String revenue);
}
