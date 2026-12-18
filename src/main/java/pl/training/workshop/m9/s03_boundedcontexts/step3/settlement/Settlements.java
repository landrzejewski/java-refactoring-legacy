package pl.training.workshop.m9.s03_boundedcontexts.step3.settlement;

import pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire.Repertoire;
import pl.training.workshop.shared.Money;

/** Krok 3: rozliczenia pytają repertuar o {@code details} i oddają wynik tłumaczowi. */
public final class Settlements {
    private final Repertoire repertoire;

    public Settlements(Repertoire repertoire) {
        this.repertoire = repertoire;
    }

    public String settle(String screeningId, Money revenue) {
        LicensedScreening screening = LicenceTranslator.toLicensed(repertoire.details(screeningId));
        return screening.distributor() + ": " + screening.contractTitle() + " "
                + screening.distributorShare(revenue);
    }
}
