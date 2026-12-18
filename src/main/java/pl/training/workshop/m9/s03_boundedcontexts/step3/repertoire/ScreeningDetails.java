package pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire;

/**
 * Język opublikowany repertuaru: stabilny kontrakt dla innych kontekstów. Wieloznaczne {@code special}
 * ma tu nazwę, która mówi, co naprawdę się wydarzy: pokaz z gościem.
 *
 * <p>Zawiera pola potrzebne obu odbiorcom (format i próg VIP dla sprzedaży, dystrybutora i tydzień dla rozliczeń).
 * To świadomy kompromis: kontrakt jest szerszy niż potrzeby jednego odbiorcy, ale nie zawiera sali ani nic, czego
 * nikt poza repertuarem nie używa. Dodanie pola jest bezpieczne, zmiana nazwy wymaga uzgodnienia z odbiorcami.
 */
public record ScreeningDetails(String title, String originalTitle, String format, int vipFromRow,
        String distributor, int week, boolean guestVisit) {
}
