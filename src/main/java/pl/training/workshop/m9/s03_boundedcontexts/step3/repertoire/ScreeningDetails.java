package pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire;

/**
 * Język opublikowany repertuaru: stabilny kontrakt dla innych modułów. Wieloznaczne "special"
 * ma tu nazwę, która mówi, co naprawdę się wydarzy.
 */
public record ScreeningDetails(String title, String originalTitle, String format, int vipFromRow,
        String distributor, int week, boolean guestVisit) {
}
