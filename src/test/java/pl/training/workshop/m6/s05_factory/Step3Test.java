package pl.training.workshop.m6.s05_factory;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.time.Clock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/s05 step3")
final class Step3Test extends InvoicingContractTest {
    @Override
    protected Invoicing newInvoicing(InvoiceNumbers numbers, Clock clock) {
        return new pl.training.workshop.m6.s05_factory.step3.OrderService(numbers, clock);
    }

    @Test
    @DisplayName("realizacja zamówienia nie zna już numeracji ani zegara: tworzeniem zajmuje się fabryka")
    void creationKnowledgeLivesInFactory() {
        String service = Sources.read(Path.of("src/main/java/pl/training/workshop/m6/s05_factory/step3/OrderService.java"));
        assertFalse(service.contains("numbers.next()"));
        assertFalse(service.contains("LocalDate.now"));
    }
}
