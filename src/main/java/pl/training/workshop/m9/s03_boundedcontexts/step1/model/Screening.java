package pl.training.workshop.m9.s03_boundedcontexts.step1.model;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;

/**
 * Krok 1: wspólny model bez reguł. Cena i stawka dystrybutora mieszkają już w modułach, które ich używają.
 * Zostały same gettery, więc w kroku 2 klasę da się usunąć.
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

    public int vipFromRow() {
        return row.vipFromRow();
    }

    public String distributor() {
        return row.distributor();
    }

    public int week() {
        return row.week();
    }

    /** Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%. */
    public boolean isSpecial() {
        return row.special();
    }
}
