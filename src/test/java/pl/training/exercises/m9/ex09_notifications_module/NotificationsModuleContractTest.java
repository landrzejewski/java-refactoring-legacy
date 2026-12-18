package pl.training.exercises.m9.ex09_notifications_module;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/**
 * Kontrakt ćwiczenia: zachowanie sklepu (golden master {@code m9-ex09-notifications.txt}) jest identyczne
 * przed i po wydzieleniu powiadomień. Testy struktury opisują zależności modułu {@code notifications}.
 */
abstract class NotificationsModuleContractTest {
    static final String EXERCISE = "pl.training.exercises.m9.ex09_notifications_module";

    private final StringBuilder out = new StringBuilder();
    private ShopOperations shop;

    /** Hook wariantu: {@code ShopApp.resetAll(); return new ShopApp();}. */
    protected abstract ShopOperations newShop();

    protected abstract String variantPackage();

    /** Typy innych modułów, których używa moduł {@code notifications} (w start modułów nie ma). */
    protected Set<String> expectedNotificationDependencies() {
        return Set.of();
    }

    @BeforeEach
    void freshShop() {
        shop = newShop();
    }

    @Test
    @DisplayName("dzień sklepu daje wynik identyczny z zatwierdzonym (golden master)")
    void dayOfShopMatchesGoldenMaster() {
        shop.registerCustomer("C1", "Anna", "anna@example.com", "600100200");
        shop.registerCustomer("C2", "Bartek", "bartek@example.com", "");
        shop.registerCustomer("C3", "Firma", "biuro@firma.example", null);
        String o1 = log("placeOrder C1 express", shop.placeOrder("C1", new BigDecimal("129.99"), true));
        String o2 = log("placeOrder C2", shop.placeOrder("C2", new BigDecimal("45.00"), false));
        String o3 = log("placeOrder C3", shop.placeOrder("C3", new BigDecimal("300.00"), false));
        log("placeOrder unknown", shop.placeOrder("C9", new BigDecimal("10.00"), false));
        log("pay " + o1, shop.pay(o1));
        log("pay " + o1 + " again", shop.pay(o1));
        log("ship " + o2 + " unpaid", shop.ship(o2));
        log("pay " + o2, shop.pay(o2));
        shop.changePhone("C1", "600999888");
        shop.changePhone("C2", "700200300");
        log("ship " + o1 + " (C1 zmienila telefon)", shop.ship(o1));
        log("ship " + o2 + " (C2 dodal telefon)", shop.ship(o2));
        log("pay " + o3, shop.pay(o3));
        log("ship " + o3 + " (C3 bez telefonu)", shop.ship(o3));
        section("HISTORY C1", shop.notificationHistory("C1"));
        section("HISTORY C2", shop.notificationHistory("C2"));
        section("HISTORY C3", shop.notificationHistory("C3"));
        section("OUTBOX", shop.outbox());
        Approvals.verify("m9-ex09-notifications.txt", out.toString());
    }

    /**
     * Pułapka etapu „komunikacja”: zdarzenie niesie dane zamówienia, ale kontakt należy do modułu klientów.
     * Kopia telefonu zapamiętana przy {@code OrderPlaced} wysłałaby SMS na stary numer.
     */
    @Test
    @DisplayName("SMS o wysyłce idzie na numer aktualny w chwili wysyłki, nie z chwili zamówienia")
    void shippingNoticeUsesCurrentPhone() {
        shop.registerCustomer("C1", "Anna", "anna@example.com", "600100200");
        String order = shop.placeOrder("C1", new BigDecimal("50.00"), false);
        shop.pay(order);
        shop.changePhone("C1", "600999888");
        shop.ship(order);
        assertEquals("sms 600999888 | Paczka ZAM-1 w drodze (KURIER)", shop.outbox().getLast());
    }

    @Test
    @DisplayName("stara publiczna klasa NotificationService zostaje (fasada dla infolinii)")
    void oldNotificationServiceStaysPublic() throws Exception {
        Class<?> facade = Class.forName(variantPackage() + ".NotificationService");
        assertTrue(Modifier.isPublic(facade.getModifiers()));
        assertEquals(List.class, facade.getMethod("history", String.class).getReturnType());
    }

    @Test
    @DisplayName("brak cykli między modułami")
    void noCycles() {
        assertEquals(Set.of(), SourceDependencies.ofPackage(variantPackage()).cycles());
    }

    @Test
    @DisplayName("moduł powiadomień używa dokładnie oczekiwanych typów innych modułów")
    void notificationDependenciesAreAsExpected() {
        Set<String> actual = SourceDependencies.ofPackage(variantPackage()).foreignTypes().stream()
                .filter(entry -> entry.startsWith("notifications uses "))
                .map(entry -> entry.substring("notifications uses ".length()))
                .collect(Collectors.toCollection(TreeSet::new));
        assertEquals(new TreeSet<>(expectedNotificationDependencies()), actual);
    }

    /** Łapie naiwny ruch „reguła wyboru kanału przyda się wszystkim, dajmy ChannelPolicy do common”. */
    @Test
    @DisplayName("pakiet common nie zawiera klas reguł biznesowych")
    void commonHasNoBusinessRules() throws IOException {
        Path common = Sources.dirOf(variantPackage()).resolve("common");
        if (!Files.isDirectory(common)) {
            return;
        }
        try (Stream<Path> files = Files.walk(common)) {
            assertEquals(List.of(), files.map(path -> path.getFileName().toString())
                    .filter(name -> name.matches(".*(Policy|Rule|Channel|Notification|Template|Service)\\w*\\.java"))
                    .toList());
        }
    }

    private String log(String operation, String result) {
        out.append(operation).append(" -> ").append(result).append('\n');
        return result;
    }

    private void section(String name, List<String> lines) {
        out.append("== ").append(name).append('\n');
        lines.forEach(line -> out.append(line).append('\n'));
    }
}
