package pl.training.workshop.m8.s04_adr_living_docs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pl.training.support.SourceDependencies;

/**
 * Test samej reguły (slajd 8.5: każda reguła ma test, który pokazuje, że wykrywa naruszenie). Reguła, która
 * niczego nie wykrywa, przechodzi zawsze i niczego nie chroni.
 */
@DisplayName("m8/s04 reguła architektury - samotest")
final class ArchitectureRuleSelfTest {
    private static final String ROOT = "shop.prices";

    @TempDir
    Path root;

    @Test
    @DisplayName("podrzucony import notification w pricing jest naruszeniem")
    void detectsPlantedViolation() throws IOException {
        write("pricing/PriceService.java", "package shop.prices.pricing; import shop.prices.notification.Mailer; class PriceService {}");
        write("notification/Mailer.java", "package shop.prices.notification; public class Mailer {}");

        assertEquals(Set.of("pricing -> notification"), PricingRules.violations(SourceDependencies.of(root, ROOT)));
    }

    @Test
    @DisplayName("zależność notification -> pricing jest dozwolona")
    void allowsListenerDirection() throws IOException {
        write("pricing/PriceListener.java", "package shop.prices.pricing; public interface PriceListener {}");
        write("notification/Mailer.java", "package shop.prices.notification; import shop.prices.pricing.PriceListener; class Mailer {}");

        assertEquals(Set.of(), PricingRules.violations(SourceDependencies.of(root, ROOT)));
    }

    private void write(String relative, String content) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
