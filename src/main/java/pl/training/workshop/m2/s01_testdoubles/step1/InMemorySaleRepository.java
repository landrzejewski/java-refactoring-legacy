package pl.training.workshop.m2.s01_testdoubles.step1;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.Ports.SaleRepository;

/** Fake: prawdziwie działające, tylko uproszczone repozytorium. Test pyta je o stan. */
final class InMemorySaleRepository implements SaleRepository {
    private final Map<String, Sale> sales = new LinkedHashMap<>();

    @Override
    public String save(Sale sale) {
        String id = "S" + (sales.size() + 1);
        sales.put(id, sale);
        return id;
    }

    Sale find(String id) {
        return sales.get(id);
    }
}
