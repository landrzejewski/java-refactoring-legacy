package pl.training.workshop.m5.s07_collapsehierarchy.step2;

/**
 * Krok 2 sceny s07: klasa już nieużywana.
 *
 * Klienci tworzą salę IMAX przez {@code Hall.imax(...)}. W bibliotece ta klasa zostałaby jeszcze na
 * jedno wydanie jako {@code @Deprecated(forRemoval = true)}, żeby nie zepsuć klientów z innych repozytoriów.
 */
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        super(name, rows, seatsPerRow, rows - 1);
    }
}
