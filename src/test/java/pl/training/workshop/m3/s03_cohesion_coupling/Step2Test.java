package pl.training.workshop.m3.s03_cohesion_coupling;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s03 step2")
final class Step2Test extends FulfilmentContractTest {
    @Override
    protected Fulfilment fulfilment() {
        return new pl.training.workshop.m3.s03_cohesion_coupling.step2.ShopFulfilment();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s03_cohesion_coupling.step2";
    }

    @Override
    protected Set<String> remainingSmells() {
        return Set.of("płytki StockServiceDelegate", "wybór magazynu rozproszony");
    }
}
