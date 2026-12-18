package pl.training.workshop.m9.s03_boundedcontexts.step2.settlement;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;
import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.shared.Money;

/** Krok 2: rozliczenia tłumaczą wiersz tabeli prosto na swój model. Też znają kształt cudzej tabeli. */
public final class Settlements {
    public String settle(String screeningId, Money revenue) {
        LicensedScreening screening = licensed(ScreeningTable.find(screeningId));
        return screening.distributor() + ": " + screening.contractTitle() + " "
                + screening.distributorShare(revenue);
    }

    /** Tłumaczenie wiersza na model rozliczeń. */
    private static LicensedScreening licensed(ScreeningRow row) {
        String contractTitle = row.originalTitle() != null ? row.originalTitle() : row.title();
        return new LicensedScreening(row.distributor(), contractTitle, row.week(), row.special());
    }
}
