package pl.training.workshop.m5.s06_collapse_hierarchy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Moduł powiadomień przed i po spłaszczeniu hierarchii. Wspólne dla start i wszystkich kroków.
 *
 * <p>Testy sprawdzają wszystkie miejsca, w których pusta podklasa była znacznikiem (slajd 5.6 i „Użycia
 * hierarchii poza deklaracjami klas”): {@code instanceof} w routerze, klucze szablonów w pliku konfiguracyjnym
 * i kolumnę {@code type} w zapisanych danych.
 */
abstract class CollapseHierarchyContractTest {
    private final EventLog log = new EventLog();
    private final Outbox outbox = new Outbox() {
        @Override
        public void email(String to, String text) {
            log.record("email " + to + ": " + text);
        }

        @Override
        public void sms(String phone, String text) {
            log.record("sms " + phone + ": " + text);
        }
    };

    /** Zawartość pliku notification-templates.properties na produkcji - kluczami są dawne nazwy klas. */
    private static Properties productionTemplates() {
        Properties templates = new Properties();
        templates.setProperty("EmailNotification", "Dzień dobry, %s. Zespół ShopLegacy");
        templates.setProperty("SmsNotification", "SHOP: %s");
        return templates;
    }

    /** Hook wariantu: {@code new NotificationCenter(outbox, templates)}. */
    protected abstract NotificationService newService(Outbox outbox, Properties templates);

    private NotificationService service() {
        return newService(outbox, productionTemplates());
    }

    @Nested
    @DisplayName("tworzenie i wysyłka")
    class Sending {
        @Test
        @DisplayName("e-mail i SMS mają swoje kanały")
        void factoriesSetChannel() {
            assertEquals(Channel.EMAIL, service().email("jan@example.com", "x").channel());
            assertEquals(Channel.SMS, service().sms("+48600100200", "x").channel());
        }

        /** Łapie zamianę {@code instanceof EmailNotification} na warunek, który wysyła wszystko jedną bramką. */
        @Test
        @DisplayName("router wysyła e-mail bramką e-mail, a SMS bramką SMS")
        void routesByChannel() {
            NotificationService service = service();
            service.send(service.email("jan@example.com", "paczka ZAM-1 wysłana"));
            service.send(service.sms("+48600100200", "paczka ZAM-1 wysłana"));
            assertEquals(List.of(
                    "email jan@example.com: Dzień dobry, paczka ZAM-1 wysłana. Zespół ShopLegacy",
                    "sms +48600100200: SHOP: paczka ZAM-1 wysłana"), log.events());
        }

        /**
         * Łapie spłaszczenie hierarchii bez kroku 3: po usunięciu podklas {@code getClass().getSimpleName()} zwraca
         * {@code "Notification"}, a takiego klucza nie ma w pliku konfiguracyjnym. Projekt się kompiluje.
         */
        @Test
        @DisplayName("szablon jest znaleziony dla każdego kanału")
        void templateFoundForEveryChannel() {
            NotificationService service = service();
            for (NotificationView notification : List.of(service.email("a@example.com", "t"), service.sms("+48", "t"))) {
                service.send(notification);
            }
            assertEquals(2, log.events().size());
        }

        @Test
        @DisplayName("brak szablonu kończy się wyjątkiem z kluczem")
        void missingTemplateNamesTheKey() {
            NotificationService service = newService(outbox, new Properties());
            var error = assertThrows(IllegalStateException.class, () -> service.send(service.sms("+48", "t")));
            assertEquals("no template for SmsNotification", error.getMessage());
        }
    }

    @Nested
    @DisplayName("zapisane dane")
    class StoredData {
        /** Łapie zapisywanie nazwy kanału ({@code "EMAIL"}) albo nowej nazwy klasy w kolumnie {@code type}. */
        @Test
        @DisplayName("nowe wiersze zapisują w kolumnie type tę samą wartość co dotąd")
        void newRowsKeepStoredTypeValues() {
            NotificationService service = service();
            assertEquals(Map.of("type", "EmailNotification", "to", "jan@example.com", "body", "b"),
                    service.save(service.email("jan@example.com", "b")));
            assertEquals(Map.of("type", "SmsNotification", "to", "+48600100200", "body", "b"),
                    service.save(service.sms("+48600100200", "b")));
        }

        /** Łapie odczyt, który rozpoznaje tylko nowe wartości kolumny - wiersze sprzed refaktoryzacji by przepadły. */
        @Test
        @DisplayName("stary wiersz z type=EmailNotification nadal się wczytuje")
        void oldRowStillLoads() {
            NotificationView loaded = service().load(
                    Map.of("type", "EmailNotification", "to", "ewa@example.com", "body", "zwrot przyjęty"));
            assertEquals(Channel.EMAIL, loaded.channel());
            assertEquals("ewa@example.com", loaded.to());
            assertEquals("zwrot przyjęty", loaded.body());
        }

        @Test
        @DisplayName("wczytany SMS jest wysyłany bramką SMS")
        void loadedSmsIsRoutedAsSms() {
            NotificationService service = service();
            service.send(service.load(Map.of("type", "SmsNotification", "to", "+48600100200", "body", "kod 1234")));
            assertEquals(List.of("sms +48600100200: SHOP: kod 1234"), log.events());
        }

        @Test
        @DisplayName("nieznany typ w danych jest odrzucany z komunikatem")
        void unknownTypeIsRejected() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> service().load(Map.of("type", "PushNotification", "to", "x", "body", "y")));
            assertEquals("unknown notification type PushNotification", error.getMessage());
        }
    }
}
