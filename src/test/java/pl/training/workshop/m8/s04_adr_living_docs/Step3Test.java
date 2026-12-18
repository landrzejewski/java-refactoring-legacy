package pl.training.workshop.m8.s04_adr_living_docs;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s04 step3")
final class Step3Test extends AdrLivingDocsContractTest {
    @Override
    protected PriceAdmin admin(MailOutbox outbox) {
        return pl.training.workshop.m8.s04_adr_living_docs.step3.PriceAlertsApp.create(outbox);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s04_adr_living_docs.step3";
    }

    @Override
    protected Set<String> expectedViolations() {
        return Set.of();
    }

    @Override
    protected boolean hasAdr() {
        return true;
    }

    @Override
    protected Optional<List<TransitionalElement>> registry() {
        return Optional.of(pl.training.workshop.m8.s04_adr_living_docs.step3.TransitionalElements.ALL);
    }
}
