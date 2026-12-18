package pl.training.workshop.m9.s03_boundedcontexts.start.sales;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.m9.s03_boundedcontexts.start.model.Screening;

/** Sprzedaż: cena biletu. Reguła ceny nie leży tutaj, tylko we wspólnym {@code Screening}. */
public final class Sales {
    public String ticketPrice(String screeningId, int row) {
        Screening screening = new Screening(ScreeningTable.find(screeningId));
        return screening.price(row).toString();
    }
}
