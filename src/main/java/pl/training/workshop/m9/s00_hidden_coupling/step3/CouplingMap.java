package pl.training.workshop.m9.s00_hidden_coupling.step3;

import static pl.training.workshop.m9.s00_hidden_coupling.Coupling.Kind.CODE;
import static pl.training.workshop.m9.s00_hidden_coupling.Coupling.Kind.DATABASE;
import static pl.training.workshop.m9.s00_hidden_coupling.Coupling.Kind.MODEL;
import static pl.training.workshop.m9.s00_hidden_coupling.Coupling.Kind.TEMPORAL;

import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.workshop.m9.s00_hidden_coupling.Coupling;
import pl.training.workshop.m9.s00_hidden_coupling.CouplingDocumentation;

/**
 * Krok 3: pełna lista sprzężeń - wszystkie cztery postacie ze slajdu 9 „Postacie sprzężenia”.
 * Sprzężenia przez bazę wynikają z macierzy (dostęp do cudzej tabeli), sprzężenia przez model i czasowe
 * trzeba wpisać z wiedzy o kodzie, bo żadne narzędzie ich nie wyliczy. Ta sama lista jest w README sceny.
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
                // przez kod - to widzi analiza importów
                new Coupling("orders", "catalog", CODE, "OrderService woła CatalogService.find i czyta Product"),
                new Coupling("payments", "loyalty", CODE, "PaymentService woła LoyaltyService.award"),
                new Coupling("reports", "catalog", CODE, "ReportService woła CatalogService.find i czyta Product"),
                // przez wspólną bazę - dostęp do cudzej tabeli
                new Coupling("orders", "catalog", DATABASE, "zmniejsza products.stock z pominięciem katalogu"),
                new Coupling("payments", "orders", DATABASE, "czyta wiersz zamówienia i zapisuje orders.status = \"P\""),
                new Coupling("loyalty", "customers", DATABASE, "czyta customers.loyalty_member"),
                new Coupling("reports", "orders", DATABASE, "zna kolumny orders i kody statusów N/P"),
                // przez model - jedna klasa Product w trzech znaczeniach
                new Coupling("orders", "catalog", MODEL, "używa magazynowej części Product (stock)"),
                new Coupling("reports", "catalog", MODEL, "używa księgowej części Product (taxRate)"),
                // czasowe - awaria jednego przerywa drugi
                new Coupling("payments", "loyalty", TEMPORAL,
                        "wyjątek LoyaltyService.award po obciążeniu karty przerywa płatność"));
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
