package pl.training.workshop.m5.s02_pullupfield.start;

/**
 * Stan wyjściowy sceny s02: bilet normalny.
 *
 * Miejsce jest ustawiane setterem po utworzeniu obiektu, więc pole nie jest {@code final}
 * i przez chwilę ma wartość {@code null}. Pozostałe bilety dostają miejsce w konstruktorze.
 */
public final class StandardTicket extends Ticket {
    private String seat;

    // inny cykl życia niż w pozostałych biletach: miejsce można zmienić po utworzeniu
    public void setSeat(String seat) {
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
