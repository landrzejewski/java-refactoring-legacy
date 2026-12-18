package pl.training.workshop.m9.s00_hidden_coupling.step1;

import static pl.training.workshop.m9.s00_hidden_coupling.Coupling.Kind.CODE;

import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.workshop.m9.s00_hidden_coupling.Coupling;
import pl.training.workshop.m9.s00_hidden_coupling.CouplingDocumentation;

/**
 * Krok 1: mapa sprzężeń zaczyna się od tego, co pokazuje raport grafu importów. Test porównuje ją
 * z {@code SourceDependencies}, więc nowy import między modułami bez wpisu tutaj zatrzyma build.
 *
 * <p>Uwaga: to dopiero sprzężenie przez kod. Według tej mapy płatności, raporty i zamówienia są od siebie
 * niezależne - a nie są.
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
        return Map.of(); // krok 2
    }

    @Override
    public Set<String> tableAccess() {
        return Set.of(); // krok 2
    }
}
