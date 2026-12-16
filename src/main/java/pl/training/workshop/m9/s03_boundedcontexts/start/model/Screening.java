package pl.training.workshop.m9.s03_boundedcontexts.start.model;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;
import pl.training.workshop.shared.Money;

/**
 * Jeden wspólny model seansu dla całej firmy. Każdy dział dołożył tu swoje pola i metody,
 * a słowo "special" znaczy co innego dla repertuaru, sprzedaży i rozliczeń.
 */
public final class Screening {
    private final ScreeningRow row;

    public Screening(ScreeningRow row) {
        this.row = row;
    }

    public String title() {
        return row.title();
    }

    public String originalTitle() {
        return row.originalTitle();
    }

    public String hall() {
        return row.hall();
    }

    public String format() {
        return row.format();
    }

    public String distributor() {
        return row.distributor();
    }

    /** Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%. */
    public boolean isSpecial() {
        return row.special();
    }

    public Money price(int seatRow) {
        Money price = switch (row.format()) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("40.00");
        };
        if (seatRow >= row.vipFromRow()) {
            price = price.plus(Money.of("10.00"));
        }
        return isSpecial() ? price.plus(Money.of("5.00")) : price;
    }

    public int distributorPercent() {
        if (isSpecial() || row.week() == 1) {
            return 50;
        }
        return row.week() == 2 ? 40 : 35;
    }
}
