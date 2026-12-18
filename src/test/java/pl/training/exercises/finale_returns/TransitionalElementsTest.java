package pl.training.exercises.finale_returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.support.Sources;

/**
 * Żywa dokumentacja elementów przejściowych (slajdy 8.4 i 10, „Lista kontrolna w trakcie i po
 * refaktoryzacji”, punkt 1).
 *
 * <p>Każda fasada delegująca, przełącznik czy stara metoda zostawiona „na chwilę” ma być oznaczona
 * {@link Transitional} z właścicielem i sprawdzalnym warunkiem usunięcia. Element {@code @Deprecated} bez
 * takiego znacznika to dług bez właściciela. Na starcie lista jest pusta i test przechodzi - zaczyna
 * pilnować, gdy pojawi się pierwszy element przejściowy.
 */
@DisplayName("ćwiczenie końcowe: elementy przejściowe mają właściciela i warunek usunięcia")
final class TransitionalElementsTest {
    private static final Pattern MARKER = Pattern.compile("@Transitional\\s*\\(([^)]*)\\)", Pattern.DOTALL);
    private static final Pattern OWNER = Pattern.compile("owner\\s*=\\s*\"([^\"]*)\"");
    private static final Pattern REMOVE_WHEN = Pattern.compile("removeWhen\\s*=\\s*\"([^\"]*)\"");
    private static final Set<String> VAGUE = Set.of("", "todo", "tbd", "kiedyś", "później", "later");
    /** Ile linii wokół {@code @Deprecated} szukamy znacznika - adnotacje jednej deklaracji leżą obok siebie. */
    private static final int NEIGHBOURHOOD = 4;

    @Test
    @DisplayName("każdy element przejściowy w kodzie ćwiczenia ma właściciela i warunek usunięcia")
    void everyTransitionalElementHasOwnerAndRemovalCondition() {
        List<Path> files = Sources.javaFiles("pl.training.exercises.finale_returns.start");
        assertEquals(Set.of(), problems(files), "uzupełnij znacznik @Transitional albo usuń element przejściowy");
    }

    @Test
    @DisplayName("reguła wykrywa pusty właściciel, mglisty warunek i @Deprecated bez znacznika")
    void ruleCatchesPlantedProblems(@TempDir Path root) throws IOException {
        Path facade = root.resolve("LoyaltyFacade.java");
        Files.writeString(facade, """
                @Transitional(owner = "", removeWhen = "TODO")
                class LoyaltyFacade {
                    @Transitional(owner = "zespół zwrotów",
                                  removeWhen = "portal przeszedł na nową wycenę")
                    @Deprecated
                    void quote() { }



                    @Deprecated
                    void oldRefund() { }
                }
                """);

        assertEquals(Set.of(
                        "LoyaltyFacade.java: @Transitional bez właściciela",
                        "LoyaltyFacade.java: @Transitional bez sprawdzalnego warunku usunięcia (\"TODO\")",
                        "LoyaltyFacade.java:10: @Deprecated bez @Transitional"),
                problems(List.of(facade)));
    }

    private static Set<String> problems(List<Path> files) {
        var result = new TreeSet<String>();
        for (Path file : files) {
            String name = file.getFileName().toString();
            String text = Sources.read(file);
            Matcher marker = MARKER.matcher(text);
            while (marker.find()) {
                String owner = value(OWNER, marker.group(1));
                String removeWhen = value(REMOVE_WHEN, marker.group(1));
                if (owner.isBlank()) {
                    result.add(name + ": @Transitional bez właściciela");
                }
                if (VAGUE.contains(removeWhen.strip().toLowerCase(Locale.ROOT))) {
                    result.add(name + ": @Transitional bez sprawdzalnego warunku usunięcia (\"" + removeWhen + "\")");
                }
            }
            List<String> lines = text.lines().toList();
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).strip().startsWith("@Deprecated") && !markedNear(lines, i)) {
                    result.add(name + ":" + (i + 1) + ": @Deprecated bez @Transitional");
                }
            }
        }
        return result;
    }

    private static boolean markedNear(List<String> lines, int index) {
        for (int i = Math.max(0, index - NEIGHBOURHOOD); i <= Math.min(lines.size() - 1, index + NEIGHBOURHOOD); i++) {
            if (lines.get(i).contains("@Transitional")) {
                return true;
            }
        }
        return false;
    }

    private static String value(Pattern attribute, String arguments) {
        Matcher matcher = attribute.matcher(arguments);
        return matcher.find() ? matcher.group(1) : "";
    }
}
