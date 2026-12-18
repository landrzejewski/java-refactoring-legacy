package pl.training.workshop.m9.s00_hidden_coupling.step2;

import static pl.training.workshop.m9.s00_hidden_coupling.Coupling.Kind.CODE;

import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.workshop.m9.s00_hidden_coupling.Coupling;
import pl.training.workshop.m9.s00_hidden_coupling.CouplingDocumentation;

/**
 * Krok 2: do mapy dochodzi macierz dostępu do tabel (moduł × tabela × odczyt/zapis) i właściciel każdej
 * tabeli. Test porównuje macierz z dziennikiem dostępu bazy po przejściu wszystkich scenariuszy, więc każdy
 * nowy odczyt albo zapis cudzej tabeli wymaga świadomej zmiany tej klasy.
 *
 * <pre>
 * | moduł     | products      | customers  | orders            | loyalty_points |
 * | catalog   | odczyt, zapis |            |                   |                |
 * | customers |               | zapis      |                   |                |
 * | orders    | zapis (!)     |            | zapis             |                |
 * | payments  |               |            | odczyt, zapis (!) |                |
 * | loyalty   |               | odczyt (!) |                   | odczyt, zapis  |
 * | reports   |               |            | odczyt (!)        |                |
 * </pre>
 * (!) - dostęp do tabeli innego modułu.
 */
public final class CouplingMap implements CouplingDocumentation {

    @Override
    public List<Coupling> couplings() {
        return List.of(
                new Coupling("orders", "catalog", CODE, "OrderService woła CatalogService.find i czyta Product"),
                new Coupling("payments", "loyalty", CODE, "PaymentService woła LoyaltyService.award"),
                new Coupling("reports", "catalog", CODE, "ReportService woła CatalogService.find i czyta Product"));
    }

    @Override
    public Map<String, String> tableOwners() {
        return Map.of(
                "products", "catalog",
                "customers", "customers",
                "orders", "orders",
                "loyalty_points", "loyalty");
    }

    @Override
    public Set<String> tableAccess() {
        return Set.of(
                "catalog reads products", "catalog writes products",
                "customers writes customers",
                "orders writes orders", "orders writes products",
                "payments reads orders", "payments writes orders",
                "loyalty reads customers", "loyalty reads loyalty_points", "loyalty writes loyalty_points",
                "reports reads orders");
    }
}
