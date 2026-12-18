package pl.training.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/** Narzędzia testowe też mają testy: reguła, która nie wykrywa podrzuconego naruszenia, nic nie chroni. */
final class SupportToolsTest {
    private static final String ROOT = "shop.app";

    @TempDir
    Path root;

    @Test
    @DisplayName("SourceDependencies widzi import i nazwę kwalifikowaną z innego modułu")
    void findsImportsAndQualifiedNames() throws IOException {
        write("orders/OrderService.java", """
                package shop.app.orders;
                import shop.app.inventory.Inventory;
                class OrderService { shop.app.loyalty.Loyalty loyalty; }
                """);
        write("inventory/Inventory.java", "package shop.app.inventory; public interface Inventory {}");
        write("loyalty/Loyalty.java", "package shop.app.loyalty; public interface Loyalty {}");

        var dependencies = SourceDependencies.of(root, ROOT);

        assertEquals(Set.of("orders -> inventory", "orders -> loyalty"), dependencies.dependencies());
        assertEquals(Set.of("orders -> loyalty"),
                dependencies.violations(Map.of("orders", Set.of("inventory"))));
        assertEquals(Set.of("orders uses loyalty.Loyalty"),
                dependencies.typeViolations(Map.of("orders", Set.of("inventory.Inventory"))));
    }

    @Test
    @DisplayName("SourceDependencies wykrywa cykl pośredni")
    void detectsIndirectCycle() throws IOException {
        write("a/A.java", "package shop.app.a; import shop.app.b.B; class A {}");
        write("b/B.java", "package shop.app.b; import shop.app.c.C; public class B {}");
        write("c/C.java", "package shop.app.c; import shop.app.a.*; public class C {}");

        assertEquals(Set.of("a <-> b", "a <-> c", "b <-> c"), SourceDependencies.of(root, ROOT).cycles());
    }

    @Test
    @DisplayName("Ratchet przepuszcza stan bazowy, blokuje nowe naruszenie i nieusunięte naprawione")
    void ratchetBlocksNewAndStaleEntries() {
        Ratchet.check(List.of("a", "b"), List.of("a", "b"));
        assertThrows(AssertionFailedError.class, () -> Ratchet.check(List.of("a", "b", "c"), List.of("a", "b")));
        assertThrows(AssertionFailedError.class, () -> Ratchet.check(List.of("a"), List.of("a", "b")));
    }

    @Test
    @DisplayName("Approvals pokazuje różniącą się linię")
    void approvalsShowsDifferentLine() {
        String diff = Approvals.differences("a\nb\nc\n", "a\nX\nc\n");
        assertTrue(diff.contains("linia 2"), diff);
        assertTrue(diff.contains("zatwierdzone: b"), diff);
        assertTrue(diff.contains("otrzymane:    X"), diff);
    }

    @Test
    @DisplayName("EventLog zachowuje kolejność i filtruje po prefiksie")
    void eventLogKeepsOrder() {
        var log = new EventLog();
        log.record("charge O1");
        log.record("mail jan");
        log.record("charge O2");
        assertEquals(List.of("charge O1", "mail jan", "charge O2"), log.events());
        assertEquals(2, log.count("charge"));
    }

    private void write(String relative, String content) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
