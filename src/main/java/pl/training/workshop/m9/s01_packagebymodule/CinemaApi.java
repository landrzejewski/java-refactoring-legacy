package pl.training.workshop.m9.s01_packagebymodule;

/**
 * Stabilny kontrakt sceny: to, co widzi klient aplikacji (kasa i ekran repertuaru). Wszystkie warianty
 * (start, step1, step2, step3) go implementują, a S01EquivalenceTest sprawdza, że odpowiadają identycznie.
 * Podział na pakiety nie może go zmienić, bo to refaktoryzacja struktury, a nie zachowania.
 */
public interface CinemaApi {
    String repertoire();

    String sell(String screeningId, String email, int tickets);

    int points(String email);
}
