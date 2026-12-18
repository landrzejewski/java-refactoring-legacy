package pl.training.exercises.m9.ex09_notifications_module;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m9.ex09_notifications_module.solution.ShopApp;
import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/** Rozwiązanie: kontrakt plus test architektury z zapadką (etap 4) i ukryta tabela dziennika powiadomień. */
@DisplayName("m9/ex09 solution")
final class SolutionTest extends NotificationsModuleContractTest {
    private static final String VARIANT = EXERCISE + ".solution";

    static final Map<String, Set<String>> ALLOWED_TYPES = Map.of(
            "notifications", Set.of("common.DomainEvents", "common.Mailer", "customers.Contact",
                    "customers.CustomerService", "orders.OrderPaid", "orders.OrderPlaced", "orders.OrderShipped"),
            "orders", Set.of("common.DomainEvents"));

    /** Moduły jeszcze niewydzielone: nadal korzystają ze wspólnej bazy. */
    static final List<String> BASELINE = List.of(
            "customers uses common.ShopDb",
            "orders uses common.ShopDb");

    @Override
    protected ShopOperations newShop() {
        ShopApp.resetAll();
        return new ShopApp();
    }

    @Override
    protected String variantPackage() {
        return VARIANT;
    }

    @Override
    protected Set<String> expectedNotificationDependencies() {
        return ALLOWED_TYPES.get("notifications");
    }

    @Test
    @DisplayName("zależności między modułami: dozwolone albo w stanie bazowym (zapadka)")
    void dependenciesMatchAllowListWithRatchet() {
        Ratchet.check(SourceDependencies.ofPackage(VARIANT).typeViolations(ALLOWED_TYPES), BASELINE);
    }

    @Test
    @DisplayName("dziennik powiadomień jest wnętrzem modułu - nie jest publiczny")
    void notificationLogIsHidden() throws ClassNotFoundException {
        assertFalse(Modifier.isPublic(Class.forName(VARIANT + ".notifications.NotificationLog").getModifiers()));
    }
}
