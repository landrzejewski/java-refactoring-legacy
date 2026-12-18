package pl.training.exercises.m1.ex06_notification_patches;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m1.ex06_notification_patches.solution.MessageLimit;
import pl.training.support.Sources;

@DisplayName("m1/ex06 solution")
final class SolutionTest extends NotificationsContractTest {
    @Override
    protected Notifications composer() {
        return new pl.training.exercises.m1.ex06_notification_patches.solution.NotificationComposer();
    }

    @Test
    @DisplayName("reguła wspólna ma własny test: krótki tekst dostaje podpis")
    void messageLimitSignsShortText() {
        assertEquals("abc -ShopLegacy", MessageLimit.signAndFit("abc"));
    }

    @Test
    @DisplayName("limit 160 występuje tylko w MessageLimit")
    void limitLivesInOnePlace() {
        List<String> files = Sources.javaFiles("pl.training.exercises.m1.ex06_notification_patches.solution").stream()
                .filter(file -> Sources.read(file).matches("(?s).*\\b16[01]\\b.*"))
                .map(Path::getFileName).map(Path::toString).toList();
        assertEquals(List.of("MessageLimit.java"), files);
    }
}
