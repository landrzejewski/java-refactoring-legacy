package pl.training.workshop.m8.s04_adr_living_docs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m8/s04 step4")
final class Step4Test extends AdrLivingDocsContractTest {
    @Override
    protected PriceAdmin admin(MailOutbox outbox) {
        return pl.training.workshop.m8.s04_adr_living_docs.step4.PriceAlertsApp.create(outbox);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s04_adr_living_docs.step4";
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
        return Optional.of(pl.training.workshop.m8.s04_adr_living_docs.step4.TransitionalElements.ALL);
    }

    @Test
    @DisplayName("dokument jest dokładnie tym, co generuje rejestr - ręczna edycja pliku kończy się czerwonym testem")
    void documentIsGeneratedFromRegistry() {
        assertEquals(pl.training.workshop.m8.s04_adr_living_docs.step4.TransitionalElements.markdown(),
                Sources.read(documentPath()),
                "uruchom TransitionalElements.main z argumentem " + documentPath());
    }
}
