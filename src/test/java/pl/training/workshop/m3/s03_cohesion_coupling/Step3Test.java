package pl.training.workshop.m3.s03_cohesion_coupling;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s03 step3")
final class Step3Test extends FulfilmentContractTest {
    @Override
    protected Fulfilment fulfilment() {
        return new pl.training.workshop.m3.s03_cohesion_coupling.step3.ShopFulfilment();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s03_cohesion_coupling.step3";
    }

    @Override
    protected Set<String> remainingSmells() {
        return Set.of("płytki StockServiceDelegate");
    }
}
