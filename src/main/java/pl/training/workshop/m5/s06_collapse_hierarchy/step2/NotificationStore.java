package pl.training.workshop.m5.s06_collapse_hierarchy.step2;

import java.util.Map;

/**
 * Zapis do tabeli powiadomień. Kolumna {@code type} to kolumna rozróżniająca typ: trzyma nazwę klasy.
 * W tabeli leżą już miliony wierszy z wartościami {@code EmailNotification} i {@code SmsNotification}.
 */
class NotificationStore {
    Map<String, String> toRow(Notification notification) {
        return Map.of("type", notification.getClass().getSimpleName(),
                "to", notification.to(),
                "body", notification.body());
    }

    Notification fromRow(Map<String, String> row) {
        return switch (row.get("type")) {
            case "EmailNotification" -> Notification.email(row.get("to"), row.get("body"));
            case "SmsNotification" -> Notification.sms(row.get("to"), row.get("body"));
            default -> throw new IllegalArgumentException("unknown notification type " + row.get("type"));
        };
    }
}
