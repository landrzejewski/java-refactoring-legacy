package pl.training.workshop.m9.s01_packagebymodule;

/** Stabilny kontrakt sceny: to, co widzi klient aplikacji. Podział na pakiety nie może go zmienić. */
public interface CinemaApi {
    String repertoire();

    String sell(String screeningId, String email, int tickets);

    int points(String email);
}
