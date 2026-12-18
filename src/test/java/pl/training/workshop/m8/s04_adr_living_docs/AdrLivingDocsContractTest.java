package pl.training.workshop.m8.s04_adr_living_docs;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/**
 * Kontrakt sceny 8.4. Zachowanie alertów cenowych jest takie samo w każdym kroku. Kroki różnią się tym,
 * co ze struktury i dokumentacji da się sprawdzić automatycznie:
 *
 * <pre>
 * | wariant | ADR-0001 | reguła pricing -/-> notification | rejestr elementów przejściowych | dokument |
 * | start   | -        | naruszona                        | -                               | ręczny, nieaktualny |
 * | step1   | jest     | naruszona (decyzja przed kodem)  | -                               | ręczny, nieaktualny |
 * | step2   | jest     | spełniona                        | -                               | ręczny, nieaktualny |
 * | step3   | jest     | spełniona                        | jest                            | ręczny, sprawdzany  |
 * | step4   | jest     | spełniona                        | jest                            | generowany          |
 * </pre>
 */
abstract class AdrLivingDocsContractTest {
    private final EventLog log = new EventLog();
    private PriceAdmin admin;

    /** Hook wariantu: punkt wejścia {@code PriceAlertsApp.create(outbox)}. */
    protected abstract PriceAdmin admin(MailOutbox outbox);

    /** Hook wariantu: pakiet wariantu (testy czytają jego źródła i dokumenty). */
    protected abstract String variantPackage();

    /** Hook wariantu: naruszenia reguły z ADR-0001 oczekiwane w tym kroku. */
    protected abstract Set<String> expectedViolations();

    /** Hook wariantu: czy istnieje zapis decyzji (od step1). */
    protected abstract boolean hasAdr();

    /** Hook wariantu: rejestr elementów przejściowych w kodzie (od step3). */
    protected abstract Optional<List<TransitionalElement>> registry();

    private Path variantDir() {
        return Sources.dirOf(variantPackage());
    }

    private PriceAdmin admin() {
        if (admin == null) {
            admin = admin((to, subject) -> log.record("mail " + to + " " + subject + " (cena w systemie: "
                    + admin.price("BOOK-1") + ")"));
            admin.addProduct("BOOK-1", new BigDecimal("89.00"));
            admin.addProduct("MUG-1", new BigDecimal("24.50"));
        }
        return admin;
    }

    @Nested
    @DisplayName("alerty cenowe (każdy wariant)")
    class Behaviour {
        @Test
        @DisplayName("obniżka: e-mail do każdego subskrybenta, wysłany po zapisaniu nowej ceny")
        void priceDropMailsSubscribersAfterSave() {
            admin().subscribe("BOOK-1", "anna@example.com");
            admin().subscribe("BOOK-1", "bartek@example.com");
            admin().changePrice("BOOK-1", new BigDecimal("79.00"));
            assertEquals(List.of(
                    "mail anna@example.com Cena spadla: BOOK-1 79.00 (cena w systemie: 79.00)",
                    "mail bartek@example.com Cena spadla: BOOK-1 79.00 (cena w systemie: 79.00)"), log.events());
        }

        @Test
        @DisplayName("podwyżka, ta sama cena i produkt bez subskrybentów: żadnych wiadomości")
        void noMailWithoutDrop() {
            admin().subscribe("BOOK-1", "anna@example.com");
            admin().changePrice("BOOK-1", new BigDecimal("99.00"));
            admin().changePrice("BOOK-1", new BigDecimal("99.00"));
            admin().changePrice("MUG-1", new BigDecimal("19.00"));
            assertEquals(List.of(), log.events());
            assertEquals(new BigDecimal("99.00"), admin().price("BOOK-1"));
        }
    }

    @Nested
    @DisplayName("zapis decyzji i test architektury")
    class Decision {
        @Test
        @DisplayName("reguła z ADR-0001: pricing nie zależy od notification")
        void pricingDoesNotDependOnNotification() {
            assertEquals(expectedViolations(), PricingRules.violations(SourceDependencies.ofPackage(variantPackage())));
        }

        @Test
        @DisplayName("ADR ma części wzoru Nygarda: status, kontekst, decyzja, konsekwencje i alternatywy")
        void adrHasNygardSections() {
            assumeTrue(hasAdr(), "zapis decyzji pojawia się w step1");
            String adr = Sources.read(variantDir().resolve(PricingRules.ADR));
            assertAll(List.of("# ADR-0001", "## Status", "## Kontekst", "## Decyzja", "## Konsekwencje",
                    "## Rozważane alternatywy").stream()
                    .map(section -> () -> assertTrue(adr.contains(section), "brak części " + section)));
        }

        @Test
        @DisplayName("egzekwowana reguła ma przyjęty zapis decyzji - sam test nie wyjaśnia, dlaczego")
        void enforcedRuleIsBackedByAcceptedAdr() {
            assumeTrue(expectedViolations().isEmpty(), "reguła jest spełniona od step2");
            Path adr = variantDir().resolve(PricingRules.ADR);
            assertTrue(Files.exists(adr), "brak " + PricingRules.ADR);
            assertTrue(Sources.read(adr).contains("## Status\n\nPrzyjęta"), "ADR nie ma statusu Przyjęta");
        }
    }

    @Nested
    @DisplayName("dokumentacja żywa (od step3)")
    class LivingDocumentation {
        private List<TransitionalElement> elements() {
            assumeTrue(registry().isPresent(), "rejestr elementów przejściowych pojawia się w step3");
            return registry().get();
        }

        @Test
        @DisplayName("dokument wymienia dokładnie te elementy przejściowe, które są w rejestrze w kodzie")
        void documentMatchesRegistry() {
            List<TransitionalElement> elements = elements();
            assertEquals(new HashSet<>(elements), documentedElements());
        }

        @Test
        @DisplayName("każdy wpis rejestru wskazuje istniejący element kodu")
        void registryPointsToExistingCode() {
            assertAll(elements().stream().map(element -> () -> {
                String[] parts = element.name().split("#");
                Path file = variantDir().resolve(parts[0].replace('.', '/') + ".java");
                assertTrue(Files.exists(file), "brak pliku dla " + element.name());
                assertTrue(Sources.read(file).contains(parts[1]), "brak " + parts[1] + " w " + file);
            }));
        }

        @Test
        @DisplayName("każdy element przejściowy ma właściciela i warunek usunięcia")
        void everyElementHasOwnerAndRemovalCondition() {
            assertAll(elements().stream().map(element -> () -> {
                assertFalse(element.owner().isBlank(), "właściciel: " + element.name());
                assertFalse(element.removeWhen().isBlank(), "warunek usunięcia: " + element.name());
            }));
        }
    }

    /** Wiersze tabeli z {@code docs/transitional-elements.md} wariantu. */
    protected Set<TransitionalElement> documentedElements() {
        Set<TransitionalElement> rows = new HashSet<>();
        for (String line : Sources.read(documentPath()).lines().toList()) {
            if (line.startsWith("| `")) {
                String[] cells = line.substring(1, line.length() - 1).split("\\|");
                rows.add(new TransitionalElement(cells[0].strip().replace("`", ""), cells[1].strip(), cells[2].strip()));
            }
        }
        return rows;
    }

    protected Path documentPath() {
        return variantDir().resolve("docs/transitional-elements.md");
    }
}
