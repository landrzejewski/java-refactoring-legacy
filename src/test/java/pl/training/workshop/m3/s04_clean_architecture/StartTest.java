package pl.training.workshop.m3.s04_clean_architecture;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s04 start")
final class StartTest extends OrderEndpointContractTest {
    @Override
    protected OrderEndpoint compose(Jdbc jdbc, Smtp smtp) {
        return pl.training.workshop.m3.s04_clean_architecture.start.ShopApplication.compose(jdbc, smtp);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s04_clean_architecture.start";
    }

    /** Jeszcze nie ma modułu core - test architektury nie ma czego sprawdzać (granica nie istnieje). */
    @Override
    protected Set<String> knownViolations() {
        return Set.of();
    }
}
