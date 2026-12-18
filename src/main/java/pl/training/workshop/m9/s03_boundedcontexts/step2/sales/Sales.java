package pl.training.workshop.m9.s03_boundedcontexts.step2.sales;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;
import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.shared.Money;

/** Krok 2: sprzedaż tłumaczy wiersz tabeli prosto na swój model. Zna jednak kształt cudzej tabeli. */
public final class Sales {
    public String ticketPrice(String screeningId, int row) {
        return priced(ScreeningTable.find(screeningId)).priceFor(row).toString();
    }

    /** Tłumaczenie wiersza na model sprzedaży. */
    private static PricedScreening priced(ScreeningRow row) {
        Money basePrice = switch (row.format()) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("40.00");
        };
        return new PricedScreening(basePrice, row.vipFromRow(), row.special() ? Money.of("5.00") : Money.ZERO);
    }
}
