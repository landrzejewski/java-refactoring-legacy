package pl.training.workshop.m9.s03_boundedcontexts;

/**
 * Stabilny kontrakt sceny: plakat (repertuar), cena biletu (sprzedaż) i rozliczenie z dystrybutorem
 * (rozliczenia). Trzy działy pytają o ten sam seans, każdy o co innego. S03EquivalenceTest sprawdza, że rozdzielenie
 * modeli nie zmienia żadnej odpowiedzi.
 */
public interface CinemaApi {
    String poster(String screeningId);

    String ticketPrice(String screeningId, int row);

    String settle(String screeningId, String revenue);
}
