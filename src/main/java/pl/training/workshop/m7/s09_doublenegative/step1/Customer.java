package pl.training.workshop.m7.s09_doublenegative.step1;

/**
 * Klient z pozytywnym predykatem vip() obok starego komponentu notVip (krok 1; w kroku 2 bez zmian).
 *
 * vip() zwraca dokładne dopełnienie notVip, więc obie nazwy zawsze się zgadzają.
 * To stan przejściowy: stara i nowa nazwa współistnieją, a użycia migrujemy po jednym.
 */
public record Customer(String email, boolean notVip) {
    public boolean vip() {
        return !notVip;
    }
}
