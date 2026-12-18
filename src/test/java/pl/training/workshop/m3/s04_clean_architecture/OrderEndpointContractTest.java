package pl.training.workshop.m3.s04_clean_architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/**
 * Kontrakt sceny m3/s04. Test charakteryzujący kontrolera (odpowiedź, wiersz, dokładna treść wiadomości,
 * kolejność) oraz test architektury z zapadką: reguła zależności „core nie zależy od niczego na zewnątrz”.
 */
abstract class OrderEndpointContractTest {
    private static final Pattern TECHNICAL_TYPE = Pattern.compile("\\b(Jdbc|Smtp)\\b");

    private final EventLog log = new EventLog();
    private final Jdbc jdbc = (sql, params) -> {
        log.record("SQL " + sql + " " + Arrays.toString(params));
        return 1;
    };
    private final Smtp smtp = (to, body) -> log.record("MAIL " + to + " " + body);

    protected abstract OrderEndpoint compose(Jdbc jdbc, Smtp smtp);

    protected abstract String variantPackage();

    /** Hook: znane naruszenia reguły zależności (stan bazowy zapadki) dla tego wariantu. */
    protected abstract Set<String> knownViolations();

    @Test
    @DisplayName("odpowiedź 201 z identyfikatorem")
    void respondsCreated() {
        assertEquals("201 1", compose(jdbc, smtp).create(Map.of("email", "anna@example.com", "amount", "100.00")));
    }

    /**
     * Test charakteryzujący: kwota w wiadomości ma 4 miejsca po przecinku (100.00 x 1.23 = 123.0000), bo stary
     * kod nie zaokrągla. „Poprawka” setScale(2) przy wydzielaniu przypadku użycia zmieni zachowanie - to
     * osobna decyzja, osobny commit i osobny test.
     */
    @Test
    @DisplayName("najpierw zapis w bazie, potem wiadomość o dokładnej treści")
    void savesThenNotifiesWithExactText() {
        compose(jdbc, smtp).create(Map.of("email", "anna@example.com", "amount", "100.00"));
        assertEquals(List.of(
                "SQL INSERT INTO orders (email, total) VALUES (?, ?) [anna@example.com, 123.0000]",
                "MAIL anna@example.com Zamówienie 1 na kwotę 123.0000"), log.events());
    }

    /**
     * Zapadka (punkt 8.5): obecne naruszenia są zapisane w hooku. Nowe naruszenie (np. import adaptera
     * w core) i naruszenie już naprawione, a niewykreślone, kończą test błędem.
     */
    @Test
    @DisplayName("reguła zależności: core nie zależy od adapterów ani od techniki (zapadka)")
    void dependencyRule() {
        Set<String> violations = new TreeSet<>(SourceDependencies.ofPackage(variantPackage())
                .violations(Map.of("adapter", Set.of("core"), "core", Set.of())));
        Path core = Sources.dirOf(variantPackage()).resolve("core");
        if (Files.isDirectory(core)) {
            for (Path file : Sources.javaFiles(variantPackage() + ".core")) {
                var matcher = TECHNICAL_TYPE.matcher(Sources.read(file));
                while (matcher.find()) {
                    violations.add("core uses " + matcher.group(1));
                }
            }
        }
        Ratchet.check(violations, knownViolations());
    }
}
