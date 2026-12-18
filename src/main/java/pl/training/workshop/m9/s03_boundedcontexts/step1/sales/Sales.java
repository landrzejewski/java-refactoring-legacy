package pl.training.workshop.m9.s03_boundedcontexts.step1.sales;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.m9.s03_boundedcontexts.step1.model.Screening;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: sprzedaż ma własny model. Metoda {@code priced} to mała metoda tłumacząca: jedyne miejsce w module,
 * które wie, że dopłata wynika z flagi {@code special}.
 */
public final class Sales {
    public String ticketPrice(String screeningId, int row) {
        return priced(new Screening(ScreeningTable.find(screeningId))).priceFor(row).toString();
    }

    /** Tłumaczenie wspólnego modelu na model sprzedaży. */
    private static PricedScreening priced(Screening screening) {
        Money basePrice = switch (screening.format()) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("40.00");
        };
        return new PricedScreening(basePrice, screening.vipFromRow(),
                screening.isSpecial() ? Money.of("5.00") : Money.ZERO);
    }
}
