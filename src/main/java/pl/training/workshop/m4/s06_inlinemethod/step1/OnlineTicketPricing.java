package pl.training.workshop.m4.s06_inlinemethod.step1;

import java.math.BigDecimal;

/**
 * Sprzedaż internetowa: ta sama cena biletu co w kasie plus opłata rezerwacyjna 2.00.
 *
 * <p>W scenie ta podklasa jest częścią kontraktu klasy bazowej TicketPricing: nadpisuje hak bookingFee
 * i nie zmienia się w żadnym kroku. Test równoważności uruchamia ją obok kasy, bo dopiero ona
 * pokazuje, czy wklejenie metody w klasie bazowej nie zgubiło dynamicznej dyspozycji.
 */
public final class OnlineTicketPricing extends TicketPricing {
    @Override
    protected BigDecimal bookingFee() {
        return new BigDecimal("2.00");
    }
}
