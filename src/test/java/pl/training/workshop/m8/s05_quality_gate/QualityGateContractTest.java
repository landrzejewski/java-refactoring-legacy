package pl.training.workshop.m8.s05_quality_gate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.opentest4j.AssertionFailedError;

import pl.training.support.Ratchet;

/**
 * Kontrakt sceny 8.5. Zachowanie stref jest takie samo w każdym kroku - także dla krajów, które w start
 * przechodziły między gałęziami {@code switch}. Bramka jakości (reguły tekstowe i {@code javac -Xlint:all})
 * jest sprawdzana zapadką względem stanu bazowego wariantu.
 */
abstract class QualityGateContractTest {

    /** Hook wariantu: punkt wejścia {@code new DeliveryZones()}. */
    protected abstract DeliveryFees fees();

    /** Hook wariantu: pakiet wariantu, którego źródła sprawdza bramka. */
    protected abstract String variantPackage();

    /** Hook wariantu: czy wariant ma stan bazowy bramki (od step1). */
    protected abstract boolean hasBaseline();

    @TempDir
    Path classes;

    private List<String> keys() {
        return QualityGate.scan(variantPackage(), classes).stream().map(QualityGate.Violation::key).toList();
    }

    @Nested
    @DisplayName("strefy dostaw (każdy wariant)")
    class Behaviour {
        @ParameterizedTest(name = "{0} -> {1} zł")
        @CsvSource({"PL, 14.99", "CZ, 14.99", "SK, 24.99", "DE, 24.99", "FR, 49.99", "NO, 49.99"})
        @DisplayName("opłata za strefę - SK dawniej przez przejście do DE")
        void feeByZone(String country, String fee) {
            assertEquals(new BigDecimal(fee), fees().feeFor(country));
        }

        @Test
        @DisplayName("etykieta w polskim formacie liczby - zamiana przestarzałego Locale nie zmienia przecinka")
        void labelKeepsPolishNumberFormat() {
            assertEquals("Z2: 24,99 zł", fees().label("SK"));
            assertEquals("Z1: 14,99 zł", fees().label("PL"));
        }

        @Test
        @DisplayName("lista krajów w ustalonej kolejności i modyfikowalna - typ generyczny to nie List.of")
        void supportedCountriesStayModifiable() {
            List<String> countries = fees().supportedCountries();
            assertEquals(List.of("PL", "CZ", "SK", "DE"), countries);
            countries.add("AT");
            assertEquals(5, countries.size());
        }
    }

    @Nested
    @DisplayName("bramka jakości")
    class Gate {
        @Test
        @DisplayName("bramka przechodzi: brak nowych naruszeń i brak naprawionych wpisów w stanie bazowym")
        void gatePassesAgainstBaseline() {
            if (!hasBaseline()) {
                List<String> rules = QualityGate.scan(variantPackage(), classes).stream()
                        .map(QualityGate.Violation::rule).toList();
                assertTrue(rules.containsAll(List.of("SYSTEM_OUT", "TODO", "javac[fallthrough]", "javac[rawtypes]",
                        "javac[deprecation]")), "start: bez stanu bazowego bramka zablokowałaby wszystko: " + rules);
                return;
            }
            Ratchet.check(keys(), QualityGate.baseline(variantPackage()));
        }

        @Test
        @DisplayName("zapadka: wpis stanu bazowego, którego nie ma już w kodzie, zatrzymuje bramkę")
        void staleBaselineEntryFailsGate() {
            assumeTrue(hasBaseline(), "stan bazowy pojawia się w step1");
            List<String> baseline = new ArrayList<>(QualityGate.baseline(variantPackage()));
            baseline.add("DeliveryZones.java TODO // naprawione, ale niewykreślone");
            assertThrows(AssertionFailedError.class, () -> Ratchet.check(keys(), baseline));
        }

        @Test
        @DisplayName("zapadka: nowe naruszenie spoza stanu bazowego zatrzymuje bramkę")
        void newViolationFailsGate() {
            assumeTrue(hasBaseline(), "stan bazowy pojawia się w step1");
            List<String> actual = new ArrayList<>(keys());
            actual.add("DeliveryZones.java SYSTEM_OUT System.out.println(\"nowy wydruk\");");
            assertThrows(AssertionFailedError.class, () -> Ratchet.check(actual, QualityGate.baseline(variantPackage())));
        }

        @Test
        @DisplayName("naruszenia mają miejsce i regułę w postaci plik:linia reguła")
        void violationsHaveLocation() {
            QualityGate.scan(variantPackage(), classes).forEach(violation ->
                    assertTrue(violation.location().matches("\\w+\\.java:\\d+ \\S+"), violation.location()));
        }

        @Test
        @DisplayName("ten sam kod daje ten sam wynik bramki (determinizm)")
        void gateIsDeterministic(@TempDir Path other) {
            assertEquals(QualityGate.scan(variantPackage(), classes), QualityGate.scan(variantPackage(), other));
        }

        @Test
        @DisplayName("stan bazowy nie ma duplikatów ani pustych wpisów")
        void baselineIsClean() {
            assumeTrue(hasBaseline(), "stan bazowy pojawia się w step1");
            List<String> baseline = QualityGate.baseline(variantPackage());
            assertEquals(baseline.stream().distinct().count(), baseline.size());
            assertFalse(baseline.stream().anyMatch(String::isBlank));
        }
    }
}
