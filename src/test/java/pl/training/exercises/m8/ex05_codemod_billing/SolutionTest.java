package pl.training.exercises.m8.ex05_codemod_billing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.Sources;

/**
 * Rozwiązanie: kontrakt zachowania plus sprawdzenia wyniku codemoda (porównanie ze start) i bramka
 * zabraniająca {@code LocalDate.now()} bez zegara w module {@code pricing}, ze stanem bazowym.
 */
@DisplayName("m8/ex05 solution")
final class SolutionTest extends BillingMigrationContractTest {
    private static final String START = "pl.training.exercises.m8.ex05_codemod_billing.start";
    private static final String SOLUTION = "pl.training.exercises.m8.ex05_codemod_billing.solution";

    @Override
    protected Checkout checkout(Billing billing, Loyalty loyalty, Clock clock) {
        return pl.training.exercises.m8.ex05_codemod_billing.solution.ShopBilling.create(billing, loyalty, clock);
    }

    private static String code(String pkg) {
        StringBuilder all = new StringBuilder();
        Sources.javaFiles(pkg).forEach(file -> all.append(Sources.read(file)).append('\n'));
        return all.toString();
    }

    private static String withoutComments(String source) {
        return source.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
    }

    private static List<String> calls(String source, String regex) {
        List<String> found = new ArrayList<>();
        Matcher matcher = Pattern.compile(regex).matcher(source);
        while (matcher.find()) {
            found.add(matcher.group().replaceAll("\\s+", " "));
        }
        return found;
    }

    @Test
    @DisplayName("nie zostało żadne billing.charge(..., true, false) - także rozbite na kilka linii")
    void noDeprecatedCapturedCallsLeft() {
        assertEquals(List.of(), calls(withoutComments(code(SOLUTION)), "billing\\s*\\.\\s*charge\\s*\\([^;]*?true,\\s*false\\s*\\)"));
    }

    @Test
    @DisplayName("loyalty.charge z identycznymi flagami jest nietknięte (inna klasa, ta sama nazwa)")
    void loyaltyCallsUntouched() {
        String regex = "loyalty\\s*\\.\\s*charge\\s*\\([^;]*\\)";
        assertEquals(calls(withoutComments(code(START)), regex), calls(withoutComments(code(SOLUTION)), regex));
    }

    @Test
    @DisplayName("billing.charge z inną kombinacją flag jest nietknięte i czeka na ręczną analizę")
    void otherFlagCombinationsUntouched() {
        String regex = "billing\\s*\\.\\s*charge\\s*\\([^;]*?false,\\s*false\\s*\\)";
        assertEquals(calls(withoutComments(code(START)), regex), calls(withoutComments(code(SOLUTION)), regex));
    }

    @Test
    @DisplayName("komentarze bez zmian: codemod zmienia wywołania, nie tekst")
    void commentsUntouched() {
        assertEquals(calls(code(START), "//[^\n]*billing\\.charge[^\n]*"), calls(code(SOLUTION), "//[^\n]*billing\\.charge[^\n]*"));
    }

    @Test
    @DisplayName("bramka pricing: LocalDate.now() bez zegara tylko ze stanu bazowego (zapadka)")
    void pricingGateWithBaseline() {
        Path dir = Sources.dirOf(SOLUTION);
        List<String> baseline = Sources.read(dir.resolve("pricing-baseline.txt")).lines()
                .filter(line -> !line.isBlank() && !line.startsWith("#")).toList();
        Ratchet.check(NowWithoutClockRule.scan(SOLUTION + ".pricing"), baseline);
    }

    @Test
    @DisplayName("stan bazowy jest krótszy niż liczba naruszeń w start - lista tylko maleje")
    void baselineSmallerThanStart() {
        assertEquals(2, NowWithoutClockRule.scan(START + ".pricing").size());
        assertEquals(1, NowWithoutClockRule.scan(SOLUTION + ".pricing").size());
    }

    @Test
    @DisplayName("reguła wykrywa podrzucony fragment i nie zgłasza wywołania z zegarem")
    void ruleDetectsPlantedFragment() {
        assertEquals(List.of("Promo.java NOW_WITHOUT_CLOCK return LocalDate.now();"),
                NowWithoutClockRule.check("Promo.java", "class P {\n    return LocalDate.now();\n    LocalDate.now(clock);\n}"));
    }

    @Test
    @DisplayName("promocja w środy liczona ze wstrzykniętego zegara (16.12.2026 to środa) - start zależał od dnia uruchomienia")
    void promoDayFromInjectedClock() {
        assertTrue(wednesdayCheckout().promoToday());
    }
}
