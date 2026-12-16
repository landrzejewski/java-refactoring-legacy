package pl.training.workshop.m9.s03_boundedcontexts.step3.sales;

import pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire.ScreeningDetails;
import pl.training.workshop.shared.Money;

/** Warstwa antykorupcyjna sprzedaży: jedyne miejsce, które zna kształt danych repertuaru. */
final class ScreeningTranslator {
    private ScreeningTranslator() {
    }

    static PricedScreening toPriced(ScreeningDetails details) {
        Money basePrice = switch (details.format()) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("40.00");
        };
        return new PricedScreening(basePrice, details.vipFromRow(),
                details.guestVisit() ? Money.of("5.00") : Money.ZERO);
    }
}
