package pl.training.workshop.m9.s03_boundedcontexts.step1.settlement;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.m9.s03_boundedcontexts.step1.model.Screening;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: rozliczenia mają własny model. Metoda {@code licensed} tłumaczy wspólny model na język rozliczeń
 * i tu zapada wybór tytułu z umowy.
 */
public final class Settlements {
    public String settle(String screeningId, Money revenue) {
        LicensedScreening screening = licensed(new Screening(ScreeningTable.find(screeningId)));
        return screening.distributor() + ": " + screening.contractTitle() + " "
                + screening.distributorShare(revenue);
    }

    /** Tłumaczenie wspólnego modelu na model rozliczeń. */
    private static LicensedScreening licensed(Screening screening) {
        String contractTitle = screening.originalTitle() != null ? screening.originalTitle() : screening.title();
        return new LicensedScreening(screening.distributor(), contractTitle, screening.week(), screening.isSpecial());
    }
}
