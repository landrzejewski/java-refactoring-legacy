package pl.training.workshop.m9.s03_boundedcontexts.step3.settlement;

import pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire.ScreeningDetails;

/**
 * Warstwa antykorupcyjna rozliczeń: jedyne miejsce w module, które zna kształt danych repertuaru. Tu zapada
 * decyzja, że pokaz z gościem rozliczamy stałą stawką, oraz wybór tytułu z umowy.
 */
final class LicenceTranslator {
    private LicenceTranslator() {
    }

    static LicensedScreening toLicensed(ScreeningDetails details) {
        String contractTitle = details.originalTitle() != null ? details.originalTitle() : details.title();
        return new LicensedScreening(details.distributor(), contractTitle, details.week(), details.guestVisit());
    }
}
