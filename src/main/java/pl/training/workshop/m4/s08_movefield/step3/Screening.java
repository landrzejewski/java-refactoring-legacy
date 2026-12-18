package pl.training.workshop.m4.s08_movefield.step3;

/**
 * Krok 3 (rozwiązanie): aktualizacja odczytów i usunięcie akcesora przejściowego.
 *
 * <p>Co się zmieniło: reguła "rząd co najmniej równy progowi" przeszła do Hall.isVip, a Screening.isVip
 * tylko pyta salę. Akcesory vipFromRow() w Screening i w Hall nie mają już użyć, więc zniknęły
 * (Safe Delete). Dane i odpowiedzialność są teraz w jednym miejscu.
 *
 * <p>Bez zmian: wycena. To kilka małych ruchów w jednym snapshocie, więc na żywo uruchamiamy test
 * po każdym z nich (Hall.isVip, Screening.isVip, SeatPricer, Safe Delete).
 */
public final class Screening {
    private final Hall hall;
    private final int format;

    public Screening(Hall hall, int format) {
        this.hall = hall;
        this.format = format;
    }

    public Hall hall() {
        return hall;
    }

    public int format() {
        return format;
    }

    public boolean isVip(int row) {
        return hall.isVip(row);
    }
}
