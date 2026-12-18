package pl.training.workshop.m5.s05_extractsubclass.step4;

import pl.training.workshop.shared.Money;

/**
 * Krok 4 sceny s05: premiera to seans z gościem i dopłatą 15.00.
 *
 * Co się zmieniło: override {@code price()} dodaje stałą {@code PREMIERE_SURCHARGE} do ceny formatu.
 * W całym kodzie nie ma już {@code if (premiere)}.
 */
public final class PremiereScreening extends Screening {
    private static final Money PREMIERE_SURCHARGE = Money.of("15.00");

    private final String guest;

    PremiereScreening(String title, String format, String guest) {
        super(title, format);
        this.guest = guest;
    }

    @Override
    public Money price() {
        // przeniesione w kroku 4 z warunku po fladze w Screening.price()
        return super.price().plus(PREMIERE_SURCHARGE);
    }

    @Override
    public String describe() {
        return super.describe() + " - premiera, gość: " + guest;
    }
}
