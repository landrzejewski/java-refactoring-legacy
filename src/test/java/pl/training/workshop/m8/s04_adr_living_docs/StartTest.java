package pl.training.workshop.m8.s04_adr_living_docs;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s04 start")
final class StartTest extends AdrLivingDocsContractTest {
    @Override
    protected PriceAdmin admin(MailOutbox outbox) {
        return pl.training.workshop.m8.s04_adr_living_docs.start.PriceAlertsApp.create(outbox);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s04_adr_living_docs.start";
    }

    @Override
    protected Set<String> expectedViolations() {
        return Set.of("pricing -> notification");
    }

    @Override
    protected boolean hasAdr() {
        return false;
    }

    @Override
    protected Optional<List<TransitionalElement>> registry() {
        return Optional.empty();
    }
}
