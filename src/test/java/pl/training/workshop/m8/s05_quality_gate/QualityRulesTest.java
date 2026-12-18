package pl.training.workshop.m8.s05_quality_gate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Każda reguła bramki ma test, który pokazuje, że naprawdę wykrywa naruszenie (slajd 8.5, „Wykonywalne
 * kryteria jakości”). Fragmenty są podrzucane jako napisy albo jako plik w {@code @TempDir}.
 */
@DisplayName("m8/s05 reguły bramki - samotesty")
final class QualityRulesTest {

    @TempDir
    Path dir;

    private static List<String> rules(String source) {
        return QualityGate.textRules("Fixture.java", source).stream().map(QualityGate.Violation::rule).toList();
    }

    @Test
    @DisplayName("SYSTEM_OUT: wydruk na konsolę w kodzie dziedziny")
    void detectsSystemOut() {
        assertEquals(List.of("SYSTEM_OUT"), rules("    System.out.println(\"x\");"));
        assertEquals(List.of("SYSTEM_OUT"), rules("    System.err.print(e);"));
    }

    @Test
    @DisplayName("TODO: zadanie zapisane w komentarzu zamiast w systemie zgłoszeń")
    void detectsTodo() {
        assertEquals(List.of("TODO"), rules("    // TODO poprawić"));
    }

    @Test
    @DisplayName("@SuppressWarnings bez uzasadnienia i wyłączenie wszystkiego na raz")
    void detectsSuppressions() {
        assertEquals(List.of("SUPPRESS_WITHOUT_REASON"), rules("    @SuppressWarnings(\"unchecked\")"));
        assertEquals(List.of("SUPPRESS_ALL"), rules("@SuppressWarnings(\"all\") // powód: stary kod"));
        assertEquals(List.of(), rules("    @SuppressWarnings(\"unchecked\") // powód: API biblioteki zwraca surową listę"));
    }

    @Test
    @DisplayName("miejsce naruszenia: plik:linia reguła, klucz stanu bazowego bez numeru linii")
    void locationAndKey() {
        QualityGate.Violation violation = QualityGate.textRules("Zones.java", "class Z {\n  // TODO x\n}").getFirst();
        assertEquals("Zones.java:2 TODO", violation.location());
        assertEquals("Zones.java TODO // TODO x", violation.key());
    }

    @Test
    @DisplayName("javac -Xlint:all: przejście między gałęziami, surowy typ, przestarzałe API")
    void detectsCompilerWarnings() throws IOException {
        Path source = dir.resolve("Fixture.java");
        Files.writeString(source, """
                import java.util.*;
                class Fixture {
                    String zone(String c) {
                        String z;
                        switch (c) {
                            case "SK":
                                z = "Z2";
                            case "DE":
                                z = "Z2";
                                break;
                            default:
                                z = "Z3";
                        }
                        return z;
                    }
                    List raw() { return new ArrayList<String>(); }
                    Locale old() { return new Locale("pl", "PL"); }
                }
                """);
        Path classes = Files.createDirectories(dir.resolve("classes"));
        List<String> found = QualityGate.compilerWarnings(List.of(source), List.of(), classes).stream()
                .map(violation -> violation.line() + " " + violation.rule()).toList();
        assertEquals(List.of("8 javac[fallthrough]", "16 javac[rawtypes]", "17 javac[deprecation]"), found);
    }
}
