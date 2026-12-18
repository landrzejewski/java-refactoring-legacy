package pl.training.workshop.m9.s09_modular_monolith;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;
import pl.training.workshop.m9.s09_modular_monolith.step4.ShopManager;

/**
 * Krok 4 (ochrona granic): oprócz kontraktu wariant ma test architektury z listą dozwolonych typów
 * i zapadką (slajd 9.9 i 8.5). Stan bazowy wymienia naruszenia, które zostały w jeszcze niewydzielonych
 * modułach - każdy z nich wciąż korzysta ze wspólnej bazy integracyjnej {@code common.LegacyDb}.
 * Lista może się tylko skracać: wydzielenie kolejnego modułu usuwa jego wpis.
 */
@DisplayName("m9/s09 step4")
final class Step4Test extends ModularMonolithContractTest {
    private static final String VARIANT = SCENE + ".step4";

    /** Docelowe granice: z jakich typów innych modułów wolno korzystać. Moduł spoza mapy - z żadnych. */
    static final Map<String, Set<String>> ALLOWED_TYPES = Map.of(
            "loyalty", Set.of("common.DomainEvents", "customers.CustomerService", "orders.ItemReturned",
                    "orders.OrderPaid"),
            "orders", Set.of("common.DomainEvents", "common.LegacyMailer", "common.LegacyPaymentGateway"));

    /** Stan bazowy: znane naruszenia w modułach, których jeszcze nie przeprowadzono przez etapy podziału. */
    static final List<String> BASELINE = List.of(
            "catalog uses common.LegacyDb",
            "customers uses common.LegacyDb",
            "invoicing uses common.LegacyDb",
            "orders uses common.LegacyDb",
            "reporting uses common.LegacyDb");

    @TempDir
    Path copy;

    @Override
    protected ShopOperations newShop(Clock clock) {
        ShopManager.resetAll();
        return new ShopManager(clock);
    }

    @Override
    protected String variantPackage() {
        return VARIANT;
    }

    @Override
    protected Set<String> expectedLoyaltyDependencies() {
        return Set.of("common.DomainEvents", "customers.CustomerService", "orders.ItemReturned", "orders.OrderPaid");
    }

    @Test
    @DisplayName("zależności między modułami: tylko dozwolone albo wymienione w stanie bazowym (zapadka)")
    void dependenciesMatchAllowListWithRatchet() {
        Ratchet.check(SourceDependencies.ofPackage(VARIANT).typeViolations(ALLOWED_TYPES), BASELINE);
    }

    @Test
    @DisplayName("tabela punktów jest wnętrzem modułu lojalności - nie jest publiczna")
    void pointsLedgerIsHidden() throws ClassNotFoundException {
        assertFalse(Modifier.isPublic(Class.forName(VARIANT + ".loyalty.PointsLedger").getModifiers()));
    }

    /** Reguła, która nie wykrywa podrzuconego naruszenia, nic nie chroni: nowy skrót przez granicę musi paść. */
    @Test
    @DisplayName("zapadka blokuje nową zależność: raport czytający saldo punktów wprost z modułu lojalności")
    void ratchetBlocksNewViolation() throws IOException {
        copyVariant();
        write("reporting/PointsReport.java", "package x; import " + VARIANT + ".loyalty.LoyaltyProgram; class PointsReport {}");
        var dependencies = SourceDependencies.of(copy, VARIANT);
        assertThrows(AssertionFailedError.class,
                () -> Ratchet.check(dependencies.typeViolations(ALLOWED_TYPES), BASELINE));
    }

    /** Stan bazowy tylko maleje: naprawione naruszenie trzeba z niego usunąć, inaczej zapadka nie przepuści zmiany. */
    @Test
    @DisplayName("zapadka wymaga skrócenia stanu bazowego, gdy moduł przestanie używać wspólnej bazy")
    void ratchetRequiresShrinkingBaseline() throws IOException {
        copyVariant();
        write("invoicing/InvoiceService.java", "package x; class InvoiceService {}");
        var dependencies = SourceDependencies.of(copy, VARIANT);
        assertThrows(AssertionFailedError.class,
                () -> Ratchet.check(dependencies.typeViolations(ALLOWED_TYPES), BASELINE));
    }

    private void copyVariant() throws IOException {
        Path source = Sources.dirOf(VARIANT);
        try (Stream<Path> files = Files.walk(source)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                Path target = copy.resolve(source.relativize(file).toString());
                Files.createDirectories(target.getParent());
                Files.copy(file, target);
            }
        }
    }

    private void write(String relative, String content) throws IOException {
        Path file = copy.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
