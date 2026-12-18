package pl.training.workshop.m6.s05_factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/s05 step4")
final class Step4Test extends InvoicingContractTest {
    @Override
    protected Invoicing newInvoicing(InvoiceNumbers numbers, Clock clock) {
        return new pl.training.workshop.m6.s05_factory.step4.OrderService(numbers, clock);
    }

    @Test
    @DisplayName("realizacja zamówienia nie zna już numeracji ani zegara: tworzeniem zajmuje się fabryka")
    void creationKnowledgeLivesInFactory() {
        String service = Sources.read(Path.of("src/main/java/pl/training/workshop/m6/s05_factory/step4/OrderService.java"));
        assertFalse(service.contains("numbers.next()"));
        assertFalse(service.contains("LocalDate.now"));
    }

    @Test
    @DisplayName("fakturę tworzą tylko metody tworzące: new Invoice( występuje wyłącznie w Invoice.java")
    void invoicesAreCreatedOnlyByCreationMethods() {
        List<String> files = Sources.javaFiles("pl.training.workshop.m6.s05_factory.step4").stream()
                .filter(file -> Sources.read(file).contains("new Invoice("))
                .map(Path::getFileName)
                .map(Path::toString)
                .toList();
        assertEquals(List.of("Invoice.java"), files);
    }
}
