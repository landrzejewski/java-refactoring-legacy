package pl.training.workshop.m3.s04_clean_architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.CustomerNotifier;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.OrderRepository;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.PlaceOrder;

@DisplayName("m3/s04 step4")
final class Step4Test extends OrderEndpointContractTest {
    @Override
    protected OrderEndpoint compose(Jdbc jdbc, Smtp smtp) {
        return pl.training.workshop.m3.s04_clean_architecture.step4.ShopApplication.compose(jdbc, smtp);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s04_clean_architecture.step4";
    }

    /** Po kroku 4 naruszeń nie ma - stan bazowy pusty, każde nowe naruszenie zatrzyma build. */
    @Override
    protected Set<String> knownViolations() {
        return Set.of();
    }

    /**
     * Od kroku 2 przypadek użycia ma porty, więc test może być jego adapterem: repozytorium i powiadomienia
     * w pamięci, bez bazy i bez poczty (architektura heksagonalna: test jako adapter).
     */
    @Test
    @DisplayName("przypadek użycia z adapterami w pamięci")
    void placeOrderWithInMemoryAdapters() {
        EventLog log = new EventLog();
        OrderRepository orders = (email, total) -> {
            log.record("save " + email + " " + total);
            return 42;
        };
        CustomerNotifier notifier = (email, id, total) -> log.record("notify " + email + " " + id + " " + total);
        long id = new PlaceOrder(orders, notifier).place("jan@example.com", new BigDecimal("10.00"));
        assertEquals(42, id);
        assertEquals(List.of("save jan@example.com 12.3000", "notify jan@example.com 42 12.3000"), log.events());
    }

    /** Korzeń kompozycji to jedyne miejsce, które tworzy adaptery (Service Locator i „new” w rdzeniu są zakazane). */
    @Test
    @DisplayName("tylko korzeń kompozycji tworzy adaptery")
    void onlyCompositionRootCreatesAdapters() {
        List<String> creators = Sources.javaFiles(variantPackage()).stream()
                .filter(file -> Sources.read(file).matches("(?s).*new (Jdbc|Smtp)\\w+\\(.*"))
                .map(file -> file.getFileName().toString())
                .toList();
        assertEquals(List.of("ShopApplication.java"), creators);
    }
}
