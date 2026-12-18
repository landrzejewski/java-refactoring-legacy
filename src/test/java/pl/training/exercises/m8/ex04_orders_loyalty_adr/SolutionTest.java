package pl.training.exercises.m8.ex04_orders_loyalty_adr;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/** Rozwiązanie: kontrakt zachowania plus ADR, test architektury z samotestem i żywa dokumentacja tras. */
@DisplayName("m8/ex04 solution")
final class SolutionTest extends OrdersLoyaltyContractTest {
    private static final String PACKAGE = "pl.training.exercises.m8.ex04_orders_loyalty_adr.solution";
    /** ADR-0001: z modułu loyalty zamówienia widzą tylko opublikowany interfejs. */
    private static final Map<String, Set<String>> ALLOWED_TYPES = Map.of("orders", Set.of("loyalty.LoyaltyApi"));

    @TempDir
    Path tempRoot;

    @Override
    protected Shop shop() {
        return pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.ShopModules.create();
    }

    @Test
    @DisplayName("orders używa z loyalty tylko LoyaltyApi")
    void ordersUseOnlyLoyaltyApi() {
        assertEquals(Set.of(), SourceDependencies.ofPackage(PACKAGE).typeViolations(ALLOWED_TYPES));
    }

    @Test
    @DisplayName("reguła wykrywa podrzucone sięgnięcie do wnętrza lojalności")
    void ruleDetectsPlantedViolation() throws IOException {
        Path file = tempRoot.resolve("orders/OrderService.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "package shop.orders; import shop.loyalty.PointsLedger; class OrderService {}");
        assertEquals(Set.of("orders uses loyalty.PointsLedger"),
                SourceDependencies.of(tempRoot, "shop").typeViolations(ALLOWED_TYPES));
    }

    @Test
    @DisplayName("ADR ma status Przyjęta i części wzoru Nygarda")
    void adrRecordsDecision() {
        String adr = Sources.read(Sources.dirOf(PACKAGE).resolve("adr/0001-orders-uses-loyalty-api.md"));
        assertAll(List.of("## Status\n\nPrzyjęta", "## Kontekst", "## Decyzja", "## Konsekwencje",
                "## Rozważane alternatywy").stream().map(part -> () -> assertTrue(adr.contains(part), part)));
    }

    @Test
    @DisplayName("dokument tras wymienia dokładnie trasy z Routes.ALL")
    void routesDocumentMatchesRouteTable() {
        Set<ApiRoute> documented = new HashSet<>();
        for (String line : Sources.read(Sources.dirOf(PACKAGE).resolve("docs/routes.md")).lines().toList()) {
            if (line.startsWith("| `")) {
                String[] cells = line.substring(1, line.length() - 1).split("\\|");
                documented.add(new ApiRoute(cells[0].strip().replace("`", ""), cells[1].strip(), cells[2].strip(),
                        cells[3].strip()));
            }
        }
        assertEquals(new HashSet<>(pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.Routes.ALL), documented);
    }

    @Test
    @DisplayName("każda trasa ma właściciela i warunek usunięcia")
    void routesHaveOwnerAndRemovalCondition() {
        assertAll(pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.Routes.ALL.stream().map(route -> () -> {
            assertFalse(route.owner().isBlank(), route.toString());
            assertFalse(route.removeWhen().isBlank(), route.toString());
        }));
    }
}
