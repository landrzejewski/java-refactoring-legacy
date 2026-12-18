package pl.training.exercises.finale_returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/**
 * Granice modułów ćwiczenia końcowego: lista dozwolonych zależności, cykle i własność tabel - z zapadką
 * (slajdy 8.5, 9.3, 9.6, 9.9).
 *
 * <p><b>Jak pracować z tym testem.</b> {@link #BASELINE} to stan bazowy: naruszenia, które dziś są w kodzie.
 * Po każdym kroku, który usuwa naruszenie, test pada z komunikatem „naruszenia już naprawione - usuń je ze
 * stanu bazowego”. Usuń wtedy wpis z listy. Dopisywać wpisów nie wolno: pilnuje tego
 * {@link #baselineOnlyShrinks()}. Na końcu lista ma być pusta.
 *
 * <p>Test nie widzi wszystkiego. Moduły to podkatalogi {@code start}, a klasy w samym {@code start}
 * (np. {@code ShopDatabase}) nie należą do żadnego modułu. Sprzężenie czasowe i przez format danych trzeba
 * sprawdzić w przeglądzie, z listą kontrolną z README.
 */
@DisplayName("ćwiczenie końcowe: granice modułów")
final class ReturnsArchitectureTest {
    private static final String ROOT = "pl.training.exercises.finale_returns.start";

    /** Docelowy kierunek zależności. Zmiana tej mapy to decyzja architektoniczna - opisz ją w commicie. */
    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "returns", Set.of("orders", "payments"),
            "notifications", Set.of("returns"),
            "orders", Set.of(),
            "payments", Set.of());

    /** Właściciel każdej tabeli (slajd 9.6). {@code AUDIT} to wspólny dziennik tylko do dopisywania. */
    private static final Map<String, String> TABLE_OWNERS = Map.of(
            "ORDERS", "orders",
            "RETURNS", "returns");

    /** Naruszenia w kodzie start - stan z dnia rozpoczęcia ćwiczenia. Nie zmieniaj. */
    private static final List<String> INITIAL = List.of(
            "returns -> notifications",
            "cycle notifications <-> returns",
            "returns uses table ORDERS");

    /** Stan bazowy zapadki. Usuwaj wpisy, gdy naruszenie znika. Nie dopisuj nowych. */
    private static final List<String> BASELINE = List.of(
            "returns -> notifications",
            "cycle notifications <-> returns",
            "returns uses table ORDERS");

    @Test
    @DisplayName("nie ma naruszeń granic spoza stanu bazowego, a naprawione zniknęły z listy")
    void noNewBoundaryViolations() {
        Ratchet.check(violations(SourceDependencies.ofPackage(ROOT), Sources.dirOf(ROOT)), BASELINE);
    }

    @Test
    @DisplayName("stan bazowy tylko maleje: nie zawiera wpisów spoza stanu początkowego")
    void baselineOnlyShrinks() {
        var added = new TreeSet<>(BASELINE);
        INITIAL.forEach(added::remove);
        assertEquals(Set.of(), added, "nowe naruszenie naprawia się w kodzie, a nie dopisuje do stanu bazowego");
    }

    @Test
    @DisplayName("reguła wykrywa podrzucone naruszenia: zależność, cykl i cudzą tabelę")
    void ruleCatchesPlantedViolations(@TempDir Path root) throws IOException {
        String pkg = "shop";
        write(root, "orders/OrderService.java", "package shop.orders; class OrderService { }");
        write(root, "returns/ReturnService.java", """
                package shop.returns;
                import shop.notifications.Mail;
                class ReturnService { void x() { ShopDatabase.ORDERS.clear(); ShopDatabase.AUDIT.clear(); } }
                """);
        write(root, "notifications/Mail.java", "package shop.notifications; import shop.returns.ReturnRecord; class Mail { }");

        Set<String> found = violations(SourceDependencies.of(root, pkg), root);

        assertTrue(found.contains("returns -> notifications"), found.toString());
        assertTrue(found.contains("cycle notifications <-> returns"), found.toString());
        assertTrue(found.contains("returns uses table ORDERS"), found.toString());
        assertEquals(3, found.size(), "AUDIT nie ma właściciela, a orders -> nic jest dozwolone: " + found);
    }

    private static Set<String> violations(SourceDependencies dependencies, Path root) {
        var result = new TreeSet<>(dependencies.violations(ALLOWED));
        dependencies.cycles().forEach(cycle -> result.add("cycle " + cycle));
        result.addAll(TableAccess.foreignTables(root, TABLE_OWNERS));
        return result;
    }

    private static void write(Path root, String relative, String content) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
