package pl.training.workshop.m3.s03_cohesion_coupling;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s03 start")
final class StartTest extends FulfilmentContractTest {
    @Override
    protected Fulfilment fulfilment() {
        return new pl.training.workshop.m3.s03_cohesion_coupling.start.ShopFulfilment();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s03_cohesion_coupling.start";
    }

    @Override
    protected Set<String> remainingSmells() {
        return Set.of("setter stanu (reguła u klientów)", "protokół wywołań QuoteBuilder", "płytki StockServiceDelegate", "wybór magazynu rozproszony");
    }

    /** Start utrwala lukę: marketplace może zejść poniżej zera. */
    @Override
    protected boolean rejectsOverselling() {
        return false;
    }
}
