package pl.training.workshop.m5.s02_pullupfield.step2;

/**
 * Krok 2 sceny s02: ujednolicenie cyklu życia pola (Remove Setting Method).
 *
 * Co się zmieniło: miejsce przychodzi w konstruktorze, pole jest {@code final}, setter zniknął.
 * Dopiero teraz trzy pola {@code seat} mają ten sam typ, znaczenie i moment inicjalizacji.
 *
 * Kompromis: miejsca biletu normalnego nie da się już zmienić po utworzeniu. Tu to zamierzone,
 * bo klient i tak ustawiał je od razu. Następny krok: przeniesienie pola do bazy.
 */
public final class StandardTicket extends Ticket {
    private final String seat;

    // zmienione w kroku 2: konstruktor zamiast settera, pole final
    public StandardTicket(String seat) {
        this.seat = seat;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "NORMAL " + seat;
    }
}
