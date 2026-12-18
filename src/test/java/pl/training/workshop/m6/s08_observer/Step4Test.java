package pl.training.workshop.m6.s08_observer;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/s08 step4")
final class Step4Test extends OrderCompletionContractTest {
    @Override
    protected OrderCompletion newCompletion(OrderRepository repository, Mailer mailer, Warehouse warehouse,
                                            LoyaltyProgram loyalty) {
        return new pl.training.workshop.m6.s08_observer.step4.ShopAssembly(repository, mailer, warehouse, loyalty)
                .orderCompletion();
    }

    @Test
    @DisplayName("podmiot nie zależy od poczty, magazynu ani lojalności")
    void subjectDoesNotKnowReceivers() {
        String source = Sources.read(Path.of("src/main/java/pl/training/workshop/m6/s08_observer/step4/OrderCompletionService.java"));
        assertFalse(source.contains("Mailer"));
        assertFalse(source.contains("Warehouse"));
        assertFalse(source.contains("LoyaltyProgram"));
    }
}
