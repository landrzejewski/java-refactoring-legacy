package pl.training.workshop.m3.s04_clean_architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;
import pl.training.workshop.m3.s04_clean_architecture.step2.web.CustomerNotifier;
import pl.training.workshop.m3.s04_clean_architecture.step2.web.OrderRepository;
import pl.training.workshop.m3.s04_clean_architecture.step2.web.PlaceOrder;

@DisplayName("m3/s04 step2")
final class Step2Test extends OrderEndpointContractTest {
    @Override
    protected OrderEndpoint compose(Jdbc jdbc, Smtp smtp) {
        return pl.training.workshop.m3.s04_clean_architecture.step2.ShopApplication.compose(jdbc, smtp);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s04_clean_architecture.step2";
    }

    /** Granica jeszcze nie istnieje: wszystko leży w web. */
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
}
