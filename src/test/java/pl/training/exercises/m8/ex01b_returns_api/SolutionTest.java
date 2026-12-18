package pl.training.exercises.m8.ex01b_returns_api;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Rozwiązanie: kontrakt start plus właściwości punktu przechwycenia i tabeli tras. */
@DisplayName("m8/ex01b solution")
final class SolutionTest extends ReturnsApiContractTest {
    @Override
    protected ReturnsApi api(ReturnsDatabase db, Clock clock) {
        return pl.training.exercises.m8.ex01b_returns_api.solution.ReturnsApplication.api(db, clock);
    }

    private RoutedReturnsApi router() {
        return assertInstanceOf(RoutedReturnsApi.class, api());
    }

    @Test
    @DisplayName("rejestrowanie i status obsługuje returns-v2, zwrot pieniędzy jeszcze legacy")
    void migrationPlan() {
        register("2026-12-10", "49.90");
        call("returnStatus", "id", "RET-1");
        call("refundReturn", "id", "RET-1");
        assertEquals(List.of("returns-v2 registerReturn", "returns-v2 returnStatus", "legacy refundReturn"), db.accessLog());
        Map<String, String> table = new LinkedHashMap<>();
        router().routes().forEach(route -> table.put(route.operation(), route.handler()));
        assertEquals(Map.of("registerReturn", "returns-v2", "returnStatus", "returns-v2", "refundReturn", "legacy"), table);
    }

    @Test
    @DisplayName("każda trasa ma właściciela i warunek usunięcia")
    void routesHaveOwnerAndRemovalCondition() {
        assertAll(router().routes().stream().map(route -> () -> {
            assertFalse(route.owner().isBlank(), route.toString());
            assertFalse(route.removeWhen().isBlank(), route.toString());
        }));
    }

    @Test
    @DisplayName("wycofanie jednej trasy przywraca starą obsługę bez zmiany odpowiedzi")
    void rollbackOneRoute() {
        router().routeTo("registerReturn", "legacy");
        assertEquals("OK RET-1 18.12.2026", register("2026-12-10", "49.90"));
        assertEquals(List.of("legacy registerReturn"), db.accessLog());
    }

    @Test
    @DisplayName("punkt przechwycenia nie zawiera reguł: nie czyta parametrów, dat ani kwot")
    void routerHoldsNoBusinessRules() {
        String source = Sources.read(Sources.dirOf("pl.training.exercises.m8.ex01b_returns_api.solution")
                .resolve("ReturnsRouter.java")).replaceAll("(?s)/\\*.*?\\*/", "");
        assertAll(List.of("param(", "params(", "LocalDate", "BigDecimal", "\"ERR").stream()
                .map(fragment -> () -> assertFalse(source.contains(fragment), "ReturnsRouter zawiera " + fragment)));
    }
}
