package pl.training.workshop.m4.s08_movefield.step1;

/**
 * Krok 1: Self-Encapsulate Field (pierwszy krok mechaniki Move Field).
 *
 * <p>Co się zmieniło: pole jest prywatne, a każdy odczyt, także wewnątrz klasy w isVip, idzie przez
 * akcesor vipFromRow(). W IntelliJ: Refactor, Encapsulate Fields, tylko getter, z opcją
 * "Use accessors even when field is accessible".
 *
 * <p>Dlaczego: teraz jest dokładnie jedno miejsce, które mówi, skąd bierze się próg. W kroku 2 zmienimy
 * tylko to miejsce, zamiast szukać każdego odczytu. Bez zmian: wycena i konstruktor.
 */
public final class Screening {
    private final Hall hall;
    private final int format;
    private final int vipFromRow;

    public Screening(Hall hall, int format, int vipFromRow) {
        this.hall = hall;
        this.format = format;
        this.vipFromRow = vipFromRow;
    }

    public Hall hall() {
        return hall;
    }

    public int format() {
        return format;
    }

    public int vipFromRow() {
        return vipFromRow;
    }

    public boolean isVip(int row) {
        return row >= vipFromRow();
    }
}
