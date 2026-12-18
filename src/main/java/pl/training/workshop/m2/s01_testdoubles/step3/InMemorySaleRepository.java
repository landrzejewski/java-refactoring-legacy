package pl.training.workshop.m2.s01_testdoubles.step3;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.Ports.SaleRepository;

/**
 * Fake: prawdziwie działające, tylko uproszczone repozytorium. Test pyta je o stan.
 *
 * <p>W odróżnieniu od stuba fake ma własną logikę: przechowuje sprzedaż w mapie i nadaje kolejne numery
 * ({@code S1}, {@code S2}, ...). Dlatego test może po sprzedaży zapytać {@link #find}, co zostało zapisane.
 * Ryzyko: fake może zachowywać się inaczej niż prawdziwa baza (unikalność, transakcje, zapytania SQL),
 * dlatego w projekcie warto uruchomić na obu ten sam test kontraktowy.
 */
final class InMemorySaleRepository implements SaleRepository {
    private final Map<String, Sale> sales = new LinkedHashMap<>();

    @Override
    public String save(Sale sale) {
        String id = "S" + (sales.size() + 1); // numeracja jak w bazie: kolejny numer dla każdego zapisu
        sales.put(id, sale);
        return id;
    }

    Sale find(String id) {
        return sales.get(id);
    }
}
