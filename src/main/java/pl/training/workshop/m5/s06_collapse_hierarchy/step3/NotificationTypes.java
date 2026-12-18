package pl.training.workshop.m5.s06_collapse_hierarchy.step3;

import pl.training.workshop.m5.s06_collapse_hierarchy.Channel;

/**
 * Krok 3: odwzorowanie kanału na nazwę typu zapisaną w danych (klucze szablonów, kolumna {@code type}).
 * Wartości to dawne nazwy klas - są częścią formatu danych i konfiguracji, więc nie mogą się zmienić
 * razem z hierarchią (slajd „Hierarchia klas w zapisanych danych”).
 */
final class NotificationTypes {
    private NotificationTypes() {
    }

    static String nameOf(Channel channel) {
        return switch (channel) {
            case EMAIL -> "EmailNotification";
            case SMS -> "SmsNotification";
        };
    }

    static Channel channelOf(String typeName) {
        return switch (typeName) {
            case "EmailNotification" -> Channel.EMAIL;
            case "SmsNotification" -> Channel.SMS;
            default -> throw new IllegalArgumentException("unknown notification type " + typeName);
        };
    }
}
