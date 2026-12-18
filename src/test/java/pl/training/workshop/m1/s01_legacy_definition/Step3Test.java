package pl.training.workshop.m1.s01_legacy_definition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m1.s01_legacy_definition.step3.Finding;
import pl.training.workshop.m1.s01_legacy_definition.step3.FindingKind;
import pl.training.workshop.m1.s01_legacy_definition.step3.OrderTotalsFindings;

/** Krok 3 dodaje opis problemu jako dane - te testy istnieją tylko dla step3. */
@DisplayName("m1/s01 step3")
final class Step3Test extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculation totals() {
        return new pl.training.workshop.m1.s01_legacy_definition.step3.OrderTotals();
    }

    @Override
    protected ConfirmationText mail() {
        return new pl.training.workshop.m1.s01_legacy_definition.step3.OrderConfirmationMail();
    }

    @Nested
    @DisplayName("krok 3: opis problemu (fakt, kontekst, konsekwencja, dowód)")
    class Findings {
        @Test
        @DisplayName("ustalenie bez dowodu nie powstaje - to opinia, nie ustalenie")
        void findingWithoutEvidenceIsRejected() {
            var error = assertThrows(IllegalArgumentException.class, () -> new Finding(FindingKind.SMELL,
                    "kod jest brzydki", "nikt go nie lubi", "będzie gorzej", " "));
            assertTrue(error.getMessage().contains("dowód"));
        }

        @Test
        @DisplayName("ustalenie bez rodzaju nie powstaje - bez rodzaju nie wiadomo, jak postępować")
        void findingWithoutKindIsRejected() {
            assertThrows(NullPointerException.class, () -> new Finding(null, "f", "k", "s", "d"));
        }

        @Test
        @DisplayName("VAT od dostawy to DEFEKT z dowodem w postaci testu")
        void shippingVatIsDefect() {
            List<Finding> defects = OrderTotalsFindings.all().stream()
                    .filter(finding -> finding.kind() == FindingKind.DEFECT).toList();
            assertEquals(1, defects.size());
            assertTrue(defects.getFirst().evidence().contains("defect_shippingNotTaxed"));
        }

        /**
         * Kopie reguły są dziś zgodne (test loyaltyCopiesAgreeAtBoundary), więc nie jest to defekt. To zapach:
         * hipoteza, którą ocenia się w kontekście planowanych zmian. Łapie odruch „duplikacja = błąd”.
         */
        @Test
        @DisplayName("dwie kopie reguły lojalnościowej to ZAPACH, a nie defekt")
        void duplicatedLoyaltyRuleIsSmellNotDefect() {
            Finding loyalty = OrderTotalsFindings.all().stream()
                    .filter(finding -> finding.fact().contains("stałego klienta")).findFirst().orElseThrow();
            assertEquals(FindingKind.SMELL, loyalty.kind());
            assertEquals("analiza w kontekście planowanych zmian", loyalty.kind().handling());
        }

        @Test
        @DisplayName("stawka VAT z ustawy to OGRANICZENIE - zespół nie ma na nią wpływu")
        void vatRateIsConstraint() {
            assertTrue(OrderTotalsFindings.all().stream()
                    .anyMatch(finding -> finding.kind() == FindingKind.CONSTRAINT && finding.fact().contains("23%")));
        }
    }
}
