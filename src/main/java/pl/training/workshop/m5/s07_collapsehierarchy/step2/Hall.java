package pl.training.workshop.m5.s07_collapsehierarchy.step2;

/**
 * Krok 2 sceny s07: Replace Constructor with Factory Method.
 *
 * Co się zmieniło: fabryka {@code Hall.imax(...)} przejmuje regułę z konstruktora {@link ImaxHall}
 * i tworzy zwykłą {@code Hall}. Wiedza o sali IMAX ma teraz nazwę w klasie, której używają klienci.
 */
public class Hall {
    private final String name;
    private final int rows;
    private final int seatsPerRow;
    private final int vipFromRow;

    public Hall(String name, int rows, int seatsPerRow, int vipFromRow) {
        this.name = name;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.vipFromRow = vipFromRow;
    }

    /** Sala IMAX: VIP zawsze w dwóch ostatnich rzędach (wiedza przeniesiona z konstruktora ImaxHall). */
    // dodane w kroku 2: reguła z konstruktora ImaxHall dostała nazwę
    public static Hall imax(String name, int rows, int seatsPerRow) {
        return new Hall(name, rows, seatsPerRow, rows - 1);
    }

    public String name() {
        return name;
    }

    public int capacity() {
        return rows * seatsPerRow;
    }

    public boolean isVip(int row) {
        return row >= vipFromRow;
    }

    public String describe() {
        return name + ": " + capacity() + " miejsc, VIP od rzędu " + vipFromRow;
    }
}
