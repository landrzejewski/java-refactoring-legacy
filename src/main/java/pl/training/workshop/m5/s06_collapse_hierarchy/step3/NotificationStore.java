package pl.training.workshop.m5.s06_collapse_hierarchy.step3;

import java.util.Map;

/**
 * Zapis do tabeli powiadomień. Kolumna {@code type} zachowuje dotychczasowe wartości ({@code EmailNotification},
 * {@code SmsNotification}), ale wyznacza je kanał (krok 3). Stare wiersze czytają się bez migracji.
 */
class NotificationStore {
    Map<String, String> toRow(Notification notification) {
        return Map.of("type", NotificationTypes.nameOf(notification.channel()),
                "to", notification.to(),
                "body", notification.body());
    }

    Notification fromRow(Map<String, String> row) {
        return switch (NotificationTypes.channelOf(row.get("type"))) {
            case EMAIL -> Notification.email(row.get("to"), row.get("body"));
            case SMS -> Notification.sms(row.get("to"), row.get("body"));
        };
    }
}
